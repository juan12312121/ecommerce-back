package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.CarritoDTO;
import com.ecommerce.backend.dto.ItemCarritoDTO;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.model.Carrito;
import com.ecommerce.backend.model.Producto;
import com.ecommerce.backend.repository.CarritoRepository;
import com.ecommerce.backend.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CarritoService {

    @Autowired
    private CarritoRepository carritoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public CarritoDTO obtenerCarritoPorUsuario(Long usuarioId) {
        List<Carrito> items = carritoRepository.findByUsuarioId(usuarioId);
        return convertirADTO(usuarioId, items);
    }

    @Transactional
    public ItemCarritoDTO agregarProducto(Long usuarioId, Long productoId, Integer cantidad) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));

        if (producto.getStock() < cantidad) {
            throw new RuntimeException("Stock insuficiente");
        }

        Carrito carrito = carritoRepository.findByUsuarioIdAndProductoId(usuarioId, productoId)
                .orElse(new Carrito());

        if (carrito.getId() == null) {
            carrito.setUsuarioId(usuarioId);
            carrito.setProductoId(productoId);
            carrito.setCantidad(cantidad);
            carrito.setFechaAgregado(LocalDateTime.now());
        } else {
            carrito.setCantidad(carrito.getCantidad() + cantidad);
        }

        Carrito carritoGuardado = carritoRepository.save(carrito);
        return convertirItemADTO(carritoGuardado);
    }

    @Transactional
    public ItemCarritoDTO actualizarCantidad(Long usuarioId, Long productoId, Integer cantidad) {
        Carrito carrito = carritoRepository.findByUsuarioIdAndProductoId(usuarioId, productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado en el carrito"));

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));

        if (producto.getStock() < cantidad) {
            throw new RuntimeException("Stock insuficiente");
        }

        carrito.setCantidad(cantidad);
        Carrito carritoActualizado = carritoRepository.save(carrito);
        return convertirItemADTO(carritoActualizado);
    }

    @Transactional
    public void eliminarProducto(Long usuarioId, Long productoId) {
        Carrito carrito = carritoRepository.findByUsuarioIdAndProductoId(usuarioId, productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado en el carrito"));
        carritoRepository.delete(carrito);
    }

    @Transactional
    public void limpiarCarrito(Long usuarioId) {
        carritoRepository.deleteByUsuarioId(usuarioId);
    }

    private CarritoDTO convertirADTO(Long usuarioId, List<Carrito> items) {
        CarritoDTO dto = new CarritoDTO();
        dto.setUsuarioId(usuarioId);

        List<ItemCarritoDTO> itemsDTO = items.stream()
                .map(this::convertirItemADTO)
                .collect(Collectors.toList());

        dto.setItems(itemsDTO);
        dto.setTotalItems(itemsDTO.stream().mapToInt(ItemCarritoDTO::getCantidad).sum());

        BigDecimal subtotal = itemsDTO.stream()
                .map(ItemCarritoDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setSubtotal(subtotal);

        return dto;
    }

    private ItemCarritoDTO convertirItemADTO(Carrito carrito) {
        ItemCarritoDTO dto = new ItemCarritoDTO();
        dto.setId(carrito.getId());
        dto.setProductoId(carrito.getProductoId());
        dto.setCantidad(carrito.getCantidad());
        dto.setFechaAgregado(carrito.getFechaAgregado());

        Producto producto = productoRepository.findById(carrito.getProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));

        dto.setProductoNombre(producto.getNombre());
        dto.setProductoImagen(producto.getImagenUrl());
        dto.setProductoPrecio(producto.getPrecio());
        dto.setProductoStock(producto.getStock());
        dto.setSubtotal(producto.getPrecio().multiply(new BigDecimal(carrito.getCantidad())));

        return dto;
    }
}
package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.*;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.model.*;
import com.ecommerce.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrdenService {

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private DetalleOrdenRepository detalleOrdenRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private DireccionRepository direccionRepository;

    @Autowired
    private CuponRepository cuponRepository;

    @Autowired
    private WebhookService webhookService;

    @Autowired
    private EmailService emailService;

    @Transactional(readOnly = true)
    public List<OrdenDTO> obtenerTodas() {
        return ordenRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrdenDTO obtenerPorId(Long id) {
        Orden orden = ordenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + id));
        return convertirADTO(orden);
    }

    @Transactional(readOnly = true)
    public List<OrdenDTO> obtenerPorUsuario(Long usuarioId) {
        return ordenRepository.findByUsuarioIdOrderByFechaOrdenDesc(usuarioId).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrdenDTO crear(CrearOrdenDTO crearOrdenDTO) {
        // Validar usuario
        Usuario usuario = usuarioRepository.findById(crearOrdenDTO.getUsuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        // Validar dirección
        Direccion direccion = direccionRepository.findById(crearOrdenDTO.getDireccionId())
                .orElseThrow(() -> new ResourceNotFoundException("Dirección no encontrada"));

        // Crear orden
        Orden orden = new Orden();
        orden.setNumeroOrden(generarNumeroOrden());
        orden.setUsuarioId(usuario.getId());
        orden.setDireccionId(direccion.getId());
        orden.setEstado(Orden.EstadoOrden.PENDIENTE);
        orden.setEstadoPago(Orden.EstadoPago.PENDIENTE);
        orden.setFechaOrden(LocalDateTime.now());
        orden.setFechaActualizacion(LocalDateTime.now());

        // Parsear método de pago
        if (crearOrdenDTO.getMetodoPago() != null) {
            orden.setMetodoPago(Orden.MetodoPago.valueOf(crearOrdenDTO.getMetodoPago()));
        }

        orden.setNotas(crearOrdenDTO.getNotas());

        // Calcular totales
        BigDecimal subtotal = BigDecimal.ZERO;
        List<DetalleOrden> detalles = new ArrayList<>();

        for (ItemOrdenDTO item : crearOrdenDTO.getItems()) {
            Producto producto = productoRepository.findById(item.getProductoId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Producto no encontrado con ID: " + item.getProductoId()));

            // Validar stock
            if (producto.getStock() < item.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para el producto: " + producto.getNombre());
            }

            // Crear detalle
            DetalleOrden detalle = new DetalleOrden();
            detalle.setProductoId(producto.getId());
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio().multiply(new BigDecimal(item.getCantidad())));
            detalle.setDescuento(BigDecimal.ZERO);

            detalles.add(detalle);
            subtotal = subtotal.add(detalle.getSubtotal());

            // Actualizar stock
            producto.setStock(producto.getStock() - item.getCantidad());
            productoRepository.save(producto);

            // Verificar stock bajo
            if (producto.getStock() < producto.getStockMinimo()) {
                webhookService.dispararWebhook(WebhookConfig.EventoWebhook.STOCK_BAJO, producto);
            }
        }

        orden.setSubtotal(subtotal);

        // Aplicar cupón si existe
        BigDecimal descuento = BigDecimal.ZERO;
        if (crearOrdenDTO.getCodigoCupon() != null && !crearOrdenDTO.getCodigoCupon().isEmpty()) {
            descuento = aplicarCupon(crearOrdenDTO.getCodigoCupon(), subtotal);
            orden.setDescuento(descuento);
        } else {
            orden.setDescuento(BigDecimal.ZERO);
        }

        // Calcular IVA (16%)
        BigDecimal iva = subtotal.subtract(descuento).multiply(new BigDecimal("0.16"));
        orden.setIva(iva);

        // Costo de envío (ejemplo fijo)
        BigDecimal costoEnvio = new BigDecimal("50.00");
        orden.setCostoEnvio(costoEnvio);

        // Total
        BigDecimal total = subtotal.subtract(descuento).add(iva).add(costoEnvio);
        orden.setTotal(total);

        // Guardar orden
        Orden ordenGuardada = ordenRepository.save(orden);

        // Guardar detalles
        for (DetalleOrden detalle : detalles) {
            detalle.setOrdenId(ordenGuardada.getId());
            detalleOrdenRepository.save(detalle);
        }

        // Enviar confirmación por email
        emailService.enviarConfirmacionOrden(ordenGuardada, usuario, detalles);

        // Disparar webhook
        webhookService.dispararWebhook(WebhookConfig.EventoWebhook.ORDEN_CREADA, ordenGuardada);

        return convertirADTO(ordenGuardada);
    }

    @Transactional
    public OrdenDTO actualizarEstado(Long id, String nuevoEstado) {
        Orden orden = ordenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + id));

        Orden.EstadoOrden estadoAnterior = orden.getEstado();
        orden.setEstado(Orden.EstadoOrden.valueOf(nuevoEstado));
        orden.setFechaActualizacion(LocalDateTime.now());

        Orden ordenActualizada = ordenRepository.save(orden);

        // Disparar webhook de cambio de estado
        webhookService.dispararWebhook(WebhookConfig.EventoWebhook.ORDEN_ACTUALIZADA, ordenActualizada);

        return convertirADTO(ordenActualizada);
    }

    @Transactional
    public void cancelar(Long id) {
        Orden orden = ordenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + id));

        if (orden.getEstado() == Orden.EstadoOrden.ENTREGADA) {
            throw new RuntimeException("No se puede cancelar una orden ya entregada");
        }

        // Restaurar stock
        List<DetalleOrden> detalles = detalleOrdenRepository.findByOrdenId(orden.getId());
        for (DetalleOrden detalle : detalles) {
            Producto producto = productoRepository.findById(detalle.getProductoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
            producto.setStock(producto.getStock() + detalle.getCantidad());
            productoRepository.save(producto);
        }

        orden.setEstado(Orden.EstadoOrden.CANCELADA);
        orden.setFechaActualizacion(LocalDateTime.now());
        ordenRepository.save(orden);
    }

    private String generarNumeroOrden() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "ORD-" + timestamp;
    }

    private BigDecimal aplicarCupon(String codigo, BigDecimal subtotal) {
        Cupon cupon = cuponRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Cupón no válido"));

        if (!cupon.getActivo()) {
            throw new RuntimeException("El cupón no está activo");
        }

        if (cupon.getFechaExpiracion() != null &&
                LocalDateTime.now().toLocalDate().isAfter(cupon.getFechaExpiracion())) {
            throw new RuntimeException("El cupón ha expirado");
        }

        if (subtotal.compareTo(cupon.getMontoMinimo()) < 0) {
            throw new RuntimeException("El monto mínimo para usar este cupón es: $" + cupon.getMontoMinimo());
        }

        if (cupon.getUsosMaximos() != null && cupon.getUsosActuales() >= cupon.getUsosMaximos()) {
            throw new RuntimeException("El cupón ha alcanzado el máximo de usos");
        }

        BigDecimal descuento;
        if (cupon.getTipo() == Cupon.TipoCupon.PORCENTAJE) {
            descuento = subtotal.multiply(cupon.getValor()).divide(new BigDecimal("100"));
        } else {
            descuento = cupon.getValor();
        }

        // Incrementar usos
        cupon.setUsosActuales(cupon.getUsosActuales() + 1);
        cuponRepository.save(cupon);

        return descuento;
    }

    private OrdenDTO convertirADTO(Orden orden) {
        OrdenDTO dto = new OrdenDTO();
        dto.setId(orden.getId());
        dto.setNumeroOrden(orden.getNumeroOrden());
        dto.setUsuarioId(orden.getUsuarioId());

        // Obtener nombre y email del usuario
        usuarioRepository.findById(orden.getUsuarioId()).ifPresent(usuario -> {
            dto.setUsuarioNombre(
                    usuario.getNombre() + " " + (usuario.getApellido() != null ? usuario.getApellido() : ""));
            dto.setUsuarioEmail(usuario.getEmail());
        });

        dto.setDireccionId(orden.getDireccionId());
        dto.setTotal(orden.getTotal());
        dto.setSubtotal(orden.getSubtotal());
        dto.setIva(orden.getIva());
        dto.setCostoEnvio(orden.getCostoEnvio());
        dto.setDescuento(orden.getDescuento());
        dto.setEstado(orden.getEstado().name());
        dto.setMetodoPago(orden.getMetodoPago().name());
        dto.setEstadoPago(orden.getEstadoPago().name());
        dto.setNumeroSeguimiento(orden.getNumeroSeguimiento());
        dto.setNotas(orden.getNotas());
        dto.setFechaOrden(orden.getFechaOrden());
        dto.setFechaActualizacion(orden.getFechaActualizacion());

        // Cargar detalles
        List<DetalleOrden> detalles = detalleOrdenRepository.findByOrdenId(orden.getId());
        dto.setDetalles(detalles.stream()
                .map(this::convertirDetalleADTO)
                .collect(Collectors.toList()));

        return dto;
    }

    private DetalleOrdenDTO convertirDetalleADTO(DetalleOrden detalle) {
        DetalleOrdenDTO dto = new DetalleOrdenDTO();
        dto.setId(detalle.getId());
        dto.setOrdenId(detalle.getOrdenId());
        dto.setProductoId(detalle.getProductoId());

        // Obtener info del producto
        productoRepository.findById(detalle.getProductoId()).ifPresent(producto -> {
            dto.setProductoNombre(producto.getNombre());
            dto.setProductoImagen(producto.getImagenUrl());
        });

        dto.setCantidad(detalle.getCantidad());
        dto.setPrecioUnitario(detalle.getPrecioUnitario());
        dto.setSubtotal(detalle.getSubtotal());
        dto.setDescuento(detalle.getDescuento());
        return dto;
    }
}
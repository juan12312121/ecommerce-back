package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ProveedorDTO;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.model.Proveedor;
import com.ecommerce.backend.repository.ProveedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProveedorService {

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Transactional(readOnly = true)
    public List<ProveedorDTO> obtenerTodos() {
        return proveedorRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProveedorDTO> obtenerActivos() {
        return proveedorRepository.findByActivoTrue().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProveedorDTO obtenerPorId(Long id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con ID: " + id));
        return convertirADTO(proveedor);
    }

    @Transactional
    public ProveedorDTO crear(ProveedorDTO proveedorDTO) {
        Proveedor proveedor = new Proveedor();
        proveedor.setNombre(proveedorDTO.getNombre());
        proveedor.setEmail(proveedorDTO.getEmail());
        proveedor.setTelefono(proveedorDTO.getTelefono());
        proveedor.setDireccion(proveedorDTO.getDireccion());
        proveedor.setContactoNombre(proveedorDTO.getContactoNombre());
        proveedor.setStockMinimo(proveedorDTO.getStockMinimo() != null ? proveedorDTO.getStockMinimo() : 10);
        proveedor.setActivo(proveedorDTO.getActivo() != null ? proveedorDTO.getActivo() : true);
        proveedor.setFechaRegistro(LocalDateTime.now());

        Proveedor proveedorGuardado = proveedorRepository.save(proveedor);
        return convertirADTO(proveedorGuardado);
    }

    @Transactional
    public ProveedorDTO actualizar(Long id, ProveedorDTO proveedorDTO) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con ID: " + id));

        proveedor.setNombre(proveedorDTO.getNombre());
        proveedor.setEmail(proveedorDTO.getEmail());
        proveedor.setTelefono(proveedorDTO.getTelefono());
        proveedor.setDireccion(proveedorDTO.getDireccion());
        proveedor.setContactoNombre(proveedorDTO.getContactoNombre());
        proveedor.setStockMinimo(proveedorDTO.getStockMinimo());
        proveedor.setActivo(proveedorDTO.getActivo());

        Proveedor proveedorActualizado = proveedorRepository.save(proveedor);
        return convertirADTO(proveedorActualizado);
    }

    @Transactional
    public void eliminar(Long id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con ID: " + id));
        proveedorRepository.delete(proveedor);
    }

    private ProveedorDTO convertirADTO(Proveedor proveedor) {
        ProveedorDTO dto = new ProveedorDTO();
        dto.setId(proveedor.getId());
        dto.setNombre(proveedor.getNombre());
        dto.setEmail(proveedor.getEmail());
        dto.setTelefono(proveedor.getTelefono());
        dto.setDireccion(proveedor.getDireccion());
        dto.setContactoNombre(proveedor.getContactoNombre());
        dto.setStockMinimo(proveedor.getStockMinimo());
        dto.setActivo(proveedor.getActivo());
        dto.setFechaRegistro(proveedor.getFechaRegistro());
        return dto;
    }
}
package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.DireccionDTO;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.model.Direccion;
import com.ecommerce.backend.repository.DireccionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DireccionService {

    @Autowired
    private DireccionRepository direccionRepository;

    @Transactional(readOnly = true)
    public List<DireccionDTO> obtenerPorUsuario(Long usuarioId) {
        return direccionRepository.findByUsuarioId(usuarioId).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DireccionDTO obtenerPorId(Long id) {
        Direccion direccion = direccionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dirección no encontrada con ID: " + id));
        return convertirADTO(direccion);
    }

    @Transactional
    public DireccionDTO crear(DireccionDTO direccionDTO) {
        Direccion direccion = new Direccion();
        direccion.setUsuarioId(direccionDTO.getUsuarioId());
        direccion.setNombreCompleto(direccionDTO.getNombreCompleto());
        direccion.setCalle(direccionDTO.getCalle());
        direccion.setNumero(direccionDTO.getNumero());
        direccion.setColonia(direccionDTO.getColonia());
        direccion.setCiudad(direccionDTO.getCiudad());
        direccion.setEstado(direccionDTO.getEstado());
        direccion.setCodigoPostal(direccionDTO.getCodigoPostal());
        direccion.setPais(direccionDTO.getPais() != null ? direccionDTO.getPais() : "México");
        direccion.setTelefono(direccionDTO.getTelefono());
        direccion.setReferencia(direccionDTO.getReferencia());
        direccion.setEsPrincipal(direccionDTO.getEsPrincipal() != null ? direccionDTO.getEsPrincipal() : false);

        // Si es principal, quitar la marca de las demás
        if (direccion.getEsPrincipal()) {
            List<Direccion> direcciones = direccionRepository.findByUsuarioId(direccion.getUsuarioId());
            direcciones.forEach(d -> {
                d.setEsPrincipal(false);
                direccionRepository.save(d);
            });
        }

        Direccion direccionGuardada = direccionRepository.save(direccion);
        return convertirADTO(direccionGuardada);
    }

    @Transactional
    public DireccionDTO actualizar(Long id, DireccionDTO direccionDTO) {
        Direccion direccion = direccionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dirección no encontrada con ID: " + id));

        direccion.setNombreCompleto(direccionDTO.getNombreCompleto());
        direccion.setCalle(direccionDTO.getCalle());
        direccion.setNumero(direccionDTO.getNumero());
        direccion.setColonia(direccionDTO.getColonia());
        direccion.setCiudad(direccionDTO.getCiudad());
        direccion.setEstado(direccionDTO.getEstado());
        direccion.setCodigoPostal(direccionDTO.getCodigoPostal());
        direccion.setPais(direccionDTO.getPais());
        direccion.setTelefono(direccionDTO.getTelefono());
        direccion.setReferencia(direccionDTO.getReferencia());
        direccion.setEsPrincipal(direccionDTO.getEsPrincipal());

        // Si es principal, quitar la marca de las demás
        if (direccion.getEsPrincipal()) {
            List<Direccion> direcciones = direccionRepository.findByUsuarioId(direccion.getUsuarioId());
            direcciones.forEach(d -> {
                if (!d.getId().equals(id)) {
                    d.setEsPrincipal(false);
                    direccionRepository.save(d);
                }
            });
        }

        Direccion direccionActualizada = direccionRepository.save(direccion);
        return convertirADTO(direccionActualizada);
    }

    @Transactional
    public void eliminar(Long id) {
        Direccion direccion = direccionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dirección no encontrada con ID: " + id));
        direccionRepository.delete(direccion);
    }

    private DireccionDTO convertirADTO(Direccion direccion) {
        DireccionDTO dto = new DireccionDTO();
        dto.setId(direccion.getId());
        dto.setUsuarioId(direccion.getUsuarioId());
        dto.setNombreCompleto(direccion.getNombreCompleto());
        dto.setCalle(direccion.getCalle());
        dto.setNumero(direccion.getNumero());
        dto.setColonia(direccion.getColonia());
        dto.setCiudad(direccion.getCiudad());
        dto.setEstado(direccion.getEstado());
        dto.setCodigoPostal(direccion.getCodigoPostal());
        dto.setPais(direccion.getPais());
        dto.setTelefono(direccion.getTelefono());
        dto.setReferencia(direccion.getReferencia());
        dto.setEsPrincipal(direccion.getEsPrincipal());
        return dto;
    }
}
package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.CuponDTO;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.model.Cupon;
import com.ecommerce.backend.repository.CuponRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CuponService {

    @Autowired
    private CuponRepository cuponRepository;

    @Transactional(readOnly = true)
    public List<CuponDTO> obtenerTodos() {
        return cuponRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CuponDTO> obtenerActivos() {
        return cuponRepository.findByActivoTrue().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CuponDTO obtenerPorId(Long id) {
        Cupon cupon = cuponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cupón no encontrado con ID: " + id));
        return convertirADTO(cupon);
    }

    @Transactional(readOnly = true)
    public CuponDTO obtenerPorCodigo(String codigo) {
        Cupon cupon = cuponRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Cupón no encontrado con código: " + codigo));
        return convertirADTO(cupon);
    }

    @Transactional
    public CuponDTO crear(CuponDTO cuponDTO) {
        Cupon cupon = new Cupon();
        cupon.setCodigo(cuponDTO.getCodigo().toUpperCase());
        cupon.setDescripcion(cuponDTO.getDescripcion());
        cupon.setTipo(Cupon.TipoCupon.valueOf(cuponDTO.getTipo()));
        cupon.setValor(cuponDTO.getValor());
        cupon.setMontoMinimo(cuponDTO.getMontoMinimo());
        cupon.setFechaInicio(cuponDTO.getFechaInicio());
        cupon.setFechaExpiracion(cuponDTO.getFechaExpiracion());
        cupon.setUsosMaximos(cuponDTO.getUsosMaximos());
        cupon.setUsosActuales(0);
        cupon.setActivo(cuponDTO.getActivo() != null ? cuponDTO.getActivo() : true);

        Cupon cuponGuardado = cuponRepository.save(cupon);
        return convertirADTO(cuponGuardado);
    }

    @Transactional
    public CuponDTO actualizar(Long id, CuponDTO cuponDTO) {
        Cupon cupon = cuponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cupón no encontrado con ID: " + id));

        cupon.setCodigo(cuponDTO.getCodigo().toUpperCase());
        cupon.setDescripcion(cuponDTO.getDescripcion());
        cupon.setTipo(Cupon.TipoCupon.valueOf(cuponDTO.getTipo()));
        cupon.setValor(cuponDTO.getValor());
        cupon.setMontoMinimo(cuponDTO.getMontoMinimo());
        cupon.setFechaInicio(cuponDTO.getFechaInicio());
        cupon.setFechaExpiracion(cuponDTO.getFechaExpiracion());
        cupon.setUsosMaximos(cuponDTO.getUsosMaximos());
        cupon.setActivo(cuponDTO.getActivo());

        Cupon cuponActualizado = cuponRepository.save(cupon);
        return convertirADTO(cuponActualizado);
    }

    @Transactional
    public void eliminar(Long id) {
        Cupon cupon = cuponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cupón no encontrado con ID: " + id));
        cuponRepository.delete(cupon);
    }

    private CuponDTO convertirADTO(Cupon cupon) {
        CuponDTO dto = new CuponDTO();
        dto.setId(cupon.getId());
        dto.setCodigo(cupon.getCodigo());
        dto.setDescripcion(cupon.getDescripcion());
        dto.setTipo(cupon.getTipo().name());
        dto.setValor(cupon.getValor());
        dto.setMontoMinimo(cupon.getMontoMinimo());
        dto.setFechaInicio(cupon.getFechaInicio());
        dto.setFechaExpiracion(cupon.getFechaExpiracion());
        dto.setUsosMaximos(cupon.getUsosMaximos());
        dto.setUsosActuales(cupon.getUsosActuales());
        dto.setActivo(cupon.getActivo());
        return dto;
    }
}
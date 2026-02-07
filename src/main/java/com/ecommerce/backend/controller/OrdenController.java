package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.CrearOrdenDTO;
import com.ecommerce.backend.dto.OrdenDTO;
import com.ecommerce.backend.service.OrdenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@CrossOrigin(origins = "*", maxAge = 3600)
public class OrdenController {

    @Autowired
    private OrdenService ordenService;

    @GetMapping
    @PreAuthorize("hasAuthority('VER_ORDENES')")
    public ResponseEntity<ApiResponse<List<OrdenDTO>>> obtenerTodas() {
        try {
            List<OrdenDTO> ordenes = ordenService.obtenerTodas();
            return ResponseEntity.ok(ApiResponse.success(ordenes));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener órdenes: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrdenDTO>> obtenerPorId(@PathVariable Long id) {
        try {
            OrdenDTO orden = ordenService.obtenerPorId(id);
            return ResponseEntity.ok(ApiResponse.success(orden));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Orden no encontrada: " + e.getMessage()));
        }
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<ApiResponse<List<OrdenDTO>>> obtenerPorUsuario(@PathVariable Long usuarioId) {
        try {
            List<OrdenDTO> ordenes = ordenService.obtenerPorUsuario(usuarioId);
            return ResponseEntity.ok(ApiResponse.success(ordenes));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener órdenes del usuario: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrdenDTO>> crear(@Valid @RequestBody CrearOrdenDTO crearOrdenDTO) {
        try {
            OrdenDTO orden = ordenService.crear(crearOrdenDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Orden creada exitosamente", orden));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al crear orden: " + e.getMessage()));
        }
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('EDITAR_ORDENES')")
    public ResponseEntity<ApiResponse<OrdenDTO>> actualizarEstado(
            @PathVariable Long id,
            @RequestParam String estado) {
        try {
            OrdenDTO orden = ordenService.actualizarEstado(id, estado);
            return ResponseEntity.ok(ApiResponse.success("Estado actualizado exitosamente", orden));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al actualizar estado: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('CANCELAR_ORDENES')")
    public ResponseEntity<ApiResponse<Void>> cancelar(@PathVariable Long id) {
        try {
            ordenService.cancelar(id);
            return ResponseEntity.ok(ApiResponse.success("Orden cancelada exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al cancelar orden: " + e.getMessage()));
        }
    }
}
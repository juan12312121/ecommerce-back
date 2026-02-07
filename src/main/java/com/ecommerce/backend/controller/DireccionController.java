package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.DireccionDTO;
import com.ecommerce.backend.service.DireccionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/direcciones")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DireccionController {

    @Autowired
    private DireccionService direccionService;

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<ApiResponse<List<DireccionDTO>>> obtenerPorUsuario(@PathVariable Long usuarioId) {
        try {
            List<DireccionDTO> direcciones = direccionService.obtenerPorUsuario(usuarioId);
            return ResponseEntity.ok(ApiResponse.success(direcciones));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener direcciones: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DireccionDTO>> obtenerPorId(@PathVariable Long id) {
        try {
            DireccionDTO direccion = direccionService.obtenerPorId(id);
            return ResponseEntity.ok(ApiResponse.success(direccion));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Dirección no encontrada: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DireccionDTO>> crear(@Valid @RequestBody DireccionDTO direccionDTO) {
        try {
            DireccionDTO direccion = direccionService.crear(direccionDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Dirección creada exitosamente", direccion));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al crear dirección: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DireccionDTO>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody DireccionDTO direccionDTO) {
        try {
            DireccionDTO direccion = direccionService.actualizar(id, direccionDTO);
            return ResponseEntity.ok(ApiResponse.success("Dirección actualizada exitosamente", direccion));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al actualizar dirección: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        try {
            direccionService.eliminar(id);
            return ResponseEntity.ok(ApiResponse.success("Dirección eliminada exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al eliminar dirección: " + e.getMessage()));
        }
    }
}
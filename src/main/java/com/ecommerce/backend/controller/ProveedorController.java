package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.ProveedorDTO;
import com.ecommerce.backend.service.ProveedorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProveedorController {

    @Autowired
    private ProveedorService proveedorService;

    @GetMapping
    @PreAuthorize("hasAuthority('GESTIONAR_PROVEEDORES')")
    public ResponseEntity<ApiResponse<List<ProveedorDTO>>> obtenerTodos() {
        try {
            List<ProveedorDTO> proveedores = proveedorService.obtenerActivos();
            return ResponseEntity.ok(ApiResponse.success(proveedores));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener proveedores: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('GESTIONAR_PROVEEDORES')")
    public ResponseEntity<ApiResponse<ProveedorDTO>> obtenerPorId(@PathVariable Long id) {
        try {
            ProveedorDTO proveedor = proveedorService.obtenerPorId(id);
            return ResponseEntity.ok(ApiResponse.success(proveedor));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Proveedor no encontrado: " + e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('GESTIONAR_PROVEEDORES')")
    public ResponseEntity<ApiResponse<ProveedorDTO>> crear(@Valid @RequestBody ProveedorDTO proveedorDTO) {
        try {
            ProveedorDTO proveedor = proveedorService.crear(proveedorDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Proveedor creado exitosamente", proveedor));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al crear proveedor: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('GESTIONAR_PROVEEDORES')")
    public ResponseEntity<ApiResponse<ProveedorDTO>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProveedorDTO proveedorDTO) {
        try {
            ProveedorDTO proveedor = proveedorService.actualizar(id, proveedorDTO);
            return ResponseEntity.ok(ApiResponse.success("Proveedor actualizado exitosamente", proveedor));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al actualizar proveedor: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('GESTIONAR_PROVEEDORES')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        try {
            proveedorService.eliminar(id);
            return ResponseEntity.ok(ApiResponse.success("Proveedor eliminado exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al eliminar proveedor: " + e.getMessage()));
        }
    }
}
package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.CuponDTO;
import com.ecommerce.backend.service.CuponService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cupones")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CuponController {

    @Autowired
    private CuponService cuponService;

    @GetMapping
    @PreAuthorize("hasAuthority('GESTIONAR_CUPONES')")
    public ResponseEntity<ApiResponse<List<CuponDTO>>> obtenerTodos() {
        try {
            List<CuponDTO> cupones = cuponService.obtenerActivos();
            return ResponseEntity.ok(ApiResponse.success(cupones));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener cupones: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('GESTIONAR_CUPONES')")
    public ResponseEntity<ApiResponse<CuponDTO>> obtenerPorId(@PathVariable Long id) {
        try {
            CuponDTO cupon = cuponService.obtenerPorId(id);
            return ResponseEntity.ok(ApiResponse.success(cupon));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Cupón no encontrado: " + e.getMessage()));
        }
    }

    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<ApiResponse<CuponDTO>> obtenerPorCodigo(@PathVariable String codigo) {
        try {
            CuponDTO cupon = cuponService.obtenerPorCodigo(codigo);
            return ResponseEntity.ok(ApiResponse.success(cupon));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Cupón no encontrado: " + e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('GESTIONAR_CUPONES')")
    public ResponseEntity<ApiResponse<CuponDTO>> crear(@Valid @RequestBody CuponDTO cuponDTO) {
        try {
            CuponDTO cupon = cuponService.crear(cuponDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Cupón creado exitosamente", cupon));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al crear cupón: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('GESTIONAR_CUPONES')")
    public ResponseEntity<ApiResponse<CuponDTO>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CuponDTO cuponDTO) {
        try {
            CuponDTO cupon = cuponService.actualizar(id, cuponDTO);
            return ResponseEntity.ok(ApiResponse.success("Cupón actualizado exitosamente", cupon));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al actualizar cupón: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('GESTIONAR_CUPONES')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        try {
            cuponService.eliminar(id);
            return ResponseEntity.ok(ApiResponse.success("Cupón eliminado exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al eliminar cupón: " + e.getMessage()));
        }
    }
}
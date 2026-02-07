package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.CategoriaDTO;
import com.ecommerce.backend.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoriaDTO>>> obtenerTodas() {
        try {
            List<CategoriaDTO> categorias = categoriaService.obtenerActivas();
            return ResponseEntity.ok(ApiResponse.success(categorias));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener categorías: " + e.getMessage()));
        }
    }

    @GetMapping("/todas")
    @PreAuthorize("hasAuthority('GESTIONAR_CATEGORIAS')")
    public ResponseEntity<ApiResponse<List<CategoriaDTO>>> obtenerTodasInclusoInactivas() {
        try {
            List<CategoriaDTO> categorias = categoriaService.obtenerTodas();
            return ResponseEntity.ok(ApiResponse.success(categorias));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener categorías: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoriaDTO>> obtenerPorId(@PathVariable Long id) {
        try {
            CategoriaDTO categoria = categoriaService.obtenerPorId(id);
            return ResponseEntity.ok(ApiResponse.success(categoria));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Categoría no encontrada: " + e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('GESTIONAR_CATEGORIAS')")
    public ResponseEntity<ApiResponse<CategoriaDTO>> crear(@Valid @RequestBody CategoriaDTO categoriaDTO) {
        try {
            CategoriaDTO categoria = categoriaService.crear(categoriaDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Categoría creada exitosamente", categoria));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al crear categoría: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('GESTIONAR_CATEGORIAS')")
    public ResponseEntity<ApiResponse<CategoriaDTO>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaDTO categoriaDTO) {
        try {
            CategoriaDTO categoria = categoriaService.actualizar(id, categoriaDTO);
            return ResponseEntity.ok(ApiResponse.success("Categoría actualizada exitosamente", categoria));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al actualizar categoría: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('GESTIONAR_CATEGORIAS')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        try {
            categoriaService.eliminar(id);
            return ResponseEntity.ok(ApiResponse.success("Categoría eliminada exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al eliminar categoría: " + e.getMessage()));
        }
    }
}
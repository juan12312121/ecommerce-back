package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.ProductoDTO;
import com.ecommerce.backend.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductoDTO>>> obtenerTodos() {
        try {
            List<ProductoDTO> productos = productoService.obtenerActivos();
            return ResponseEntity.ok(ApiResponse.success(productos));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener productos: " + e.getMessage()));
        }
    }

    @GetMapping("/todos")
    @PreAuthorize("hasAuthority('VER_PRODUCTOS')")
    public ResponseEntity<ApiResponse<List<ProductoDTO>>> obtenerTodosInclusoInactivos() {
        try {
            List<ProductoDTO> productos = productoService.obtenerTodos();
            return ResponseEntity.ok(ApiResponse.success(productos));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener productos: " + e.getMessage()));
        }
    }

    @GetMapping("/destacados")
    public ResponseEntity<ApiResponse<List<ProductoDTO>>> obtenerDestacados() {
        try {
            List<ProductoDTO> productos = productoService.obtenerDestacados();
            return ResponseEntity.ok(ApiResponse.success(productos));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener productos destacados: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoDTO>> obtenerPorId(@PathVariable Long id) {
        try {
            ProductoDTO producto = productoService.obtenerPorId(id);
            return ResponseEntity.ok(ApiResponse.success(producto));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Producto no encontrado: " + e.getMessage()));
        }
    }

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<ApiResponse<List<ProductoDTO>>> obtenerPorCategoria(@PathVariable Long categoriaId) {
        try {
            List<ProductoDTO> productos = productoService.obtenerPorCategoria(categoriaId);
            return ResponseEntity.ok(ApiResponse.success(productos));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener productos por categoría: " + e.getMessage()));
        }
    }

    @GetMapping("/buscar")
    public ResponseEntity<ApiResponse<List<ProductoDTO>>> buscar(@RequestParam String q) {
        try {
            List<ProductoDTO> productos = productoService.buscarPorNombre(q);
            return ResponseEntity.ok(ApiResponse.success(productos));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al buscar productos: " + e.getMessage()));
        }
    }

    @GetMapping("/stock-bajo")
    @PreAuthorize("hasAuthority('GESTIONAR_INVENTARIO')")
    public ResponseEntity<ApiResponse<List<ProductoDTO>>> obtenerStockBajo() {
        try {
            List<ProductoDTO> productos = productoService.obtenerProductosConStockBajo();
            return ResponseEntity.ok(ApiResponse.success(productos));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener productos con stock bajo: " + e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CREAR_PRODUCTO')")
    public ResponseEntity<ApiResponse<ProductoDTO>> crear(@Valid @RequestBody ProductoDTO productoDTO) {
        try {
            ProductoDTO producto = productoService.crear(productoDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Producto creado exitosamente", producto));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al crear producto: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('EDITAR_PRODUCTO')")
    public ResponseEntity<ApiResponse<ProductoDTO>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoDTO productoDTO) {
        try {
            ProductoDTO producto = productoService.actualizar(id, productoDTO);
            return ResponseEntity.ok(ApiResponse.success("Producto actualizado exitosamente", producto));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al actualizar producto: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ELIMINAR_PRODUCTO')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        try {
            productoService.eliminar(id);
            return ResponseEntity.ok(ApiResponse.success("Producto eliminado exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al eliminar producto: " + e.getMessage()));
        }
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasAuthority('GESTIONAR_INVENTARIO')")
    public ResponseEntity<ApiResponse<Void>> actualizarStock(
            @PathVariable Long id,
            @RequestParam Integer cantidad) {
        try {
            productoService.actualizarStock(id, cantidad);
            return ResponseEntity.ok(ApiResponse.success("Stock actualizado exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al actualizar stock: " + e.getMessage()));
        }
    }
}
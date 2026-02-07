package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.CarritoDTO;
import com.ecommerce.backend.dto.ItemCarritoDTO;
import com.ecommerce.backend.service.CarritoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carrito")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<ApiResponse<CarritoDTO>> obtenerCarrito(@PathVariable Long usuarioId) {
        try {
            CarritoDTO carrito = carritoService.obtenerCarritoPorUsuario(usuarioId);
            return ResponseEntity.ok(ApiResponse.success(carrito));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener carrito: " + e.getMessage()));
        }
    }

    @PostMapping("/usuario/{usuarioId}/producto/{productoId}")
    public ResponseEntity<ApiResponse<ItemCarritoDTO>> agregarProducto(
            @PathVariable Long usuarioId,
            @PathVariable Long productoId,
            @RequestParam(defaultValue = "1") Integer cantidad) {
        try {
            ItemCarritoDTO item = carritoService.agregarProducto(usuarioId, productoId, cantidad);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Producto agregado al carrito", item));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al agregar producto: " + e.getMessage()));
        }
    }

    @PutMapping("/usuario/{usuarioId}/producto/{productoId}")
    public ResponseEntity<ApiResponse<ItemCarritoDTO>> actualizarCantidad(
            @PathVariable Long usuarioId,
            @PathVariable Long productoId,
            @RequestParam Integer cantidad) {
        try {
            ItemCarritoDTO item = carritoService.actualizarCantidad(usuarioId, productoId, cantidad);
            return ResponseEntity.ok(ApiResponse.success("Cantidad actualizada", item));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al actualizar cantidad: " + e.getMessage()));
        }
    }

    @DeleteMapping("/usuario/{usuarioId}/producto/{productoId}")
    public ResponseEntity<ApiResponse<Void>> eliminarProducto(
            @PathVariable Long usuarioId,
            @PathVariable Long productoId) {
        try {
            carritoService.eliminarProducto(usuarioId, productoId);
            return ResponseEntity.ok(ApiResponse.success("Producto eliminado del carrito", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al eliminar producto: " + e.getMessage()));
        }
    }

    @DeleteMapping("/usuario/{usuarioId}")
    public ResponseEntity<ApiResponse<Void>> limpiarCarrito(@PathVariable Long usuarioId) {
        try {
            carritoService.limpiarCarrito(usuarioId);
            return ResponseEntity.ok(ApiResponse.success("Carrito limpiado exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al limpiar carrito: " + e.getMessage()));
        }
    }
}
package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemCarritoDTO {
    private Long id;
    private Long productoId;
    private String productoNombre;
    private String productoImagen;
    private BigDecimal productoPrecio;
    private Integer productoStock;
    private Integer cantidad;
    private BigDecimal subtotal;
    private LocalDateTime fechaAgregado;
}
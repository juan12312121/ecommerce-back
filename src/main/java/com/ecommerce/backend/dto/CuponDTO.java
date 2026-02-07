package com.ecommerce.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuponDTO {
    private Long id;

    @NotBlank(message = "El código es obligatorio")
    private String codigo;

    private String descripcion;

    @NotBlank(message = "El tipo es obligatorio")
    private String tipo;

    @NotNull(message = "El valor es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El valor debe ser mayor a 0")
    private BigDecimal valor;

    private BigDecimal montoMinimo;
    private LocalDate fechaInicio;
    private LocalDate fechaExpiracion;
    private Integer usosMaximos;
    private Integer usosActuales;
    private Boolean activo;
}
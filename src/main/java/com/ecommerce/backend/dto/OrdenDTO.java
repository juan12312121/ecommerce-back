package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdenDTO {
    private Long id;
    private String numeroOrden;
    private Long usuarioId;
    private String usuarioNombre;
    private String usuarioEmail;
    private Long direccionId;
    private BigDecimal total;
    private BigDecimal subtotal;
    private BigDecimal iva;
    private BigDecimal costoEnvio;
    private BigDecimal descuento;
    private String estado;
    private String metodoPago;
    private String estadoPago;
    private String numeroSeguimiento;
    private String notas;
    private LocalDateTime fechaOrden;
    private LocalDateTime fechaActualizacion;
    private List<DetalleOrdenDTO> detalles;
}
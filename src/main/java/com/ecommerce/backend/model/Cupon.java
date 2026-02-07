package com.ecommerce.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cupones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String codigo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCupon tipo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(precision = 10, scale = 2)
    private BigDecimal montoMinimo = BigDecimal.ZERO;

    private LocalDate fechaInicio;

    private LocalDate fechaExpiracion;

    private Integer usosMaximos;

    @Column(nullable = false)
    private Integer usosActuales = 0;

    @Column(nullable = false)
    private Boolean activo = true;

    public enum TipoCupon {
        PORCENTAJE, MONTO_FIJO
    }
}
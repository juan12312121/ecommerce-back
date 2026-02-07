package com.ecommerce.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ordenes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Orden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String numeroOrden;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "direccion_id")
    private Long direccionId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(precision = 10, scale = 2)
    private BigDecimal iva = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal costoEnvio = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal descuento = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoOrden estado = EstadoOrden.PENDIENTE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MetodoPago metodoPago = MetodoPago.TARJETA;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPago estadoPago = EstadoPago.PENDIENTE;

    @Column(length = 100)
    private String numeroSeguimiento;

    @Column(columnDefinition = "TEXT")
    private String notas;

    @Column(nullable = false)
    private LocalDateTime fechaOrden = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime fechaActualizacion = LocalDateTime.now();

    // NO incluimos @ManyToOne ni @OneToMany para evitar loops
    // Solo guardamos IDs

    public enum EstadoOrden {
        PENDIENTE, CONFIRMADA, PROCESANDO, ENVIADA, ENTREGADA, CANCELADA
    }

    public enum MetodoPago {
        TARJETA, TRANSFERENCIA, EFECTIVO, PAYPAL, OXXO
    }

    public enum EstadoPago {
        PENDIENTE, PAGADO, RECHAZADO, REEMBOLSADO
    }
}
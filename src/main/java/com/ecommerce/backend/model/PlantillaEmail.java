package com.ecommerce.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "plantillas_email")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlantillaEmail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false)
    private String asunto;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String cuerpoHtml;

    @Column(columnDefinition = "TEXT")
    private String cuerpoTexto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEmail tipo;

    @Column(columnDefinition = "JSON")
    private String variables;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime fechaActualizacion = LocalDateTime.now();

    public enum TipoEmail {
        CONFIRMACION_ORDEN,
        CAMBIO_ESTADO,
        STOCK_BAJO,
        BIENVENIDA,
        RECUPERAR_PASSWORD,
        PROMOCION,
        NEWSLETTER
    }
}
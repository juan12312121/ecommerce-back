package com.ecommerce.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "cola_emails")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ColaEmail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plantilla_id")
    private Long plantillaId;

    @Column(nullable = false)
    private String destinatario;

    @Column(nullable = false)
    private String asunto;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String cuerpoHtml;

    @Column(columnDefinition = "TEXT")
    private String cuerpoTexto;

    @Column(columnDefinition = "JSON")
    private String variables;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Prioridad prioridad = Prioridad.NORMAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoEmail estado = EstadoEmail.PENDIENTE;

    @Column(nullable = false)
    private Integer intentos = 0;

    @Column(nullable = false)
    private Integer maxIntentos = 3;

    @Column(columnDefinition = "TEXT")
    private String errorMensaje;

    private LocalDateTime fechaProgramada;

    private LocalDateTime fechaEnviado;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public enum Prioridad {
        BAJA, NORMAL, ALTA, URGENTE
    }

    public enum EstadoEmail {
        PENDIENTE, ENVIANDO, ENVIADO, FALLIDO, CANCELADO
    }
}
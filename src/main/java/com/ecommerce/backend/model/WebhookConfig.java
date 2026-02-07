package com.ecommerce.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "webhooks_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebhookConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 500)
    private String url;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventoWebhook evento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MetodoHttp metodo = MetodoHttp.POST;

    @Column(columnDefinition = "JSON")
    private String headers;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public enum EventoWebhook {
        ORDEN_CREADA,
        ORDEN_ACTUALIZADA,
        STOCK_BAJO,
        PRODUCTO_CREADO,
        USUARIO_REGISTRADO
    }

    public enum MetodoHttp {
        POST, PUT, GET
    }
}
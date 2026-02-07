package com.ecommerce.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "direcciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(length = 200)
    private String nombreCompleto;

    @Column(nullable = false)
    private String calle;

    @Column(length = 20)
    private String numero;

    @Column(length = 100)
    private String colonia;

    @Column(nullable = false, length = 100)
    private String ciudad;

    @Column(nullable = false, length = 100)
    private String estado;

    @Column(nullable = false, length = 10)
    private String codigoPostal;

    @Column(length = 50)
    private String pais = "México";

    @Column(length = 20)
    private String telefono;

    @Column(columnDefinition = "TEXT")
    private String referencia;

    @Column(nullable = false)
    private Boolean esPrincipal = false;

    // NO incluimos @ManyToOne con Usuario para evitar loops
    // Solo guardamos el usuarioId
}
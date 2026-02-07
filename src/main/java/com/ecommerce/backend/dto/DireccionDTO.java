package com.ecommerce.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DireccionDTO {
    private Long id;
    private Long usuarioId;

    private String nombreCompleto;

    @NotBlank(message = "La calle es obligatoria")
    private String calle;

    private String numero;
    private String colonia;

    @NotBlank(message = "La ciudad es obligatoria")
    private String ciudad;

    @NotBlank(message = "El estado es obligatorio")
    private String estado;

    @NotBlank(message = "El código postal es obligatorio")
    private String codigoPostal;

    private String pais;
    private String telefono;
    private String referencia;
    private Boolean esPrincipal;
}
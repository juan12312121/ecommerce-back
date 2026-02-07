package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private Long rolId;
    private String rolNombre;
    private String avatarUrl;
    private Boolean activo;
    private Boolean emailVerificado;
    private LocalDateTime fechaRegistro;
    private LocalDateTime ultimoAcceso;
}
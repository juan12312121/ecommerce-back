package com.ecommerce.backend.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrearOrdenDTO {

    @NotNull(message = "El usuario es obligatorio")
    private Long usuarioId;

    @NotNull(message = "La dirección es obligatoria")
    private Long direccionId;

    @NotEmpty(message = "Debe incluir al menos un producto")
    private List<ItemOrdenDTO> items;

    private String metodoPago;
    private String notas;
    private String codigoCupon;
}
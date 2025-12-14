package com.api.service.perfil.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ProfileUpdateRequest {
    @Schema(description = "Nuevo nombre", example = "Juan Pablo")
    private String nombre;

    @Schema(description = "Nuevo apellido", example = "Pérez")
    private String apellido;

    @Schema(description = "Nuevo teléfono", example = "+56987654321")
    private String telefono;
}
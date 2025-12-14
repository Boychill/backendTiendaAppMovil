package com.api.service.auth.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;

public record RegisterRequest(
                @Schema(description = "Nombre del usuario", example = "Juan") @NotEmpty String firstName,
                @Schema(description = "Apellido del usuario", example = "Pérez") @NotEmpty String lastName,

                @Schema(description = "Correo electrónico único", example = "juan.perez@tienda.com") @NotEmpty @Email String email,
                @Schema(description = "Contraseña segura", example = "Password123!") @NotEmpty String password) {
}
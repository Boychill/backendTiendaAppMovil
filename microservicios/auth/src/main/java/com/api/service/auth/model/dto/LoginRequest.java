package com.api.service.auth.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;

public record LoginRequest(
                @Schema(description = "Correo electrónico del usuario", example = "cliente@tienda.com") @NotEmpty @Email String email,

                @Schema(description = "Contraseña del usuario", example = "Password123!") @NotEmpty String password) {
}
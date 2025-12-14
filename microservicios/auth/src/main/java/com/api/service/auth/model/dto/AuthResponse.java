package com.api.service.auth.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

public record AuthResponse(
                @Schema(description = "Token JWT de acceso (Bearer)", example = "eyJhbGciOiJIUzI1NiIsInR...") String token,

                @Schema(description = "ID único del usuario", example = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11") UUID userId,

                @Schema(description = "Correo del usuario", example = "juan.perez@tienda.com") String email,

                @Schema(description = "Rol asignado", example = "CLIENTE") String role) {
}
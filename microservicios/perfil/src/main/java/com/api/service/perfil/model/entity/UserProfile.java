package com.api.service.perfil.model.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "perfiles")
public class UserProfile {

    @Id
    @Column(name = "user_id")
    @Schema(description = "ID del usuario (Vinculado a Auth)", example = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")
    private UUID userId;

    @Column(nullable = false)
    @Schema(description = "Correo electrónico", example = "cliente@tienda.com")
    private String email;

    @Schema(description = "Nombre real", example = "Juan")
    private String nombre;

    @Schema(description = "Apellido real", example = "Pérez")
    private String apellido;

    @Schema(description = "Teléfono de contacto", example = "+56912345678")
    private String telefono;

    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Schema(description = "Lista de direcciones guardadas")
    private List<Address> addresses;
}
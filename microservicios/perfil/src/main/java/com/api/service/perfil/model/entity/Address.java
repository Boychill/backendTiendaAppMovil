package com.api.service.perfil.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "direcciones")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID interno de la dirección", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Nombre corto para identificar la dirección", example = "Casa")
    private String alias;

    @Schema(description = "Nombre de la calle", example = "Av. Siempre Viva")
    private String calle;

    @Schema(description = "Numeración", example = "742")
    private String numero;

    @Schema(description = "Comuna o Ciudad", example = "Springfield")
    private String comuna;

    @Schema(description = "Latitud GPS", example = "-33.45")
    private Double latitud;

    @Schema(description = "Longitud GPS", example = "-70.66")
    private Double longitud;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private UserProfile userProfile;
}
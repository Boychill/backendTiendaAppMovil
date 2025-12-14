package com.api.service.pedidos.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "pedidos")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Schema(description = "ID único del pedido", example = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11", accessMode = Schema.AccessMode.READ_ONLY)
    private UUID id;

    @Column(nullable = false)
    @Schema(description = "ID del usuario que compró", example = "b223c99-9c0b-4ef8-bb6d-6bb9bd380b22")
    private UUID userId;

    @Column(nullable = false)
    @Builder.Default
    @Schema(description = "Fecha de creación", example = "2025-10-30T15:30:00")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    @Schema(description = "Estado actual del pedido", example = "PENDIENTE")
    private OrderStatus status = OrderStatus.PENDIENTE;

    @Column(nullable = false)
    @Schema(description = "Total a pagar", example = "150000.0")
    private Double precioTotal;

    @Column(nullable = false)
    @Schema(description = "Dirección de despacho", example = "Av. Libertador 1234, Santiago")
    private String direccionEnvio;

    @Schema(description = "Latitud GPS", example = "-33.4489")
    private Double latitud;

    @Schema(description = "Longitud GPS", example = "-70.6693")
    private Double longitud;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Schema(description = "Lista de productos comprados")
    private List<OrderItem> items;
}
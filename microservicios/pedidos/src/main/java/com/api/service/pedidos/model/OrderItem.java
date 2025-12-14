package com.api.service.pedidos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "pedido_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Schema(description = "ID del ítem", accessMode = Schema.AccessMode.READ_ONLY)
    private UUID id;

    @Column(nullable = false)
    @Schema(description = "ID del producto (Catálogo)", example = "65b8e9a12f3b4c0012345678")
    private String productId;

    @Column(nullable = false)
    @Schema(description = "Nombre del producto al momento de compra", example = "Samsung Galaxy S24")
    private String nombre;

    @Column(nullable = false)
    @Schema(description = "Cantidad comprada", example = "2")
    private Integer cantidad;

    @Column(nullable = false)
    @Schema(description = "Precio unitario", example = "75000.0")
    private Double precio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    @JsonIgnore
    private Order order;
}
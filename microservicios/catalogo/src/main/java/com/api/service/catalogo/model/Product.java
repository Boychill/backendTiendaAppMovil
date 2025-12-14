package com.api.service.catalogo.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
public class Product {

    @Id
    @Schema(description = "ID único de MongoDB", example = "65b8e9a12f3b4c0012345678", accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @NotBlank(message = "El nombre no puede estar vacío")
    @TextIndexed(weight = 3)
    @Schema(description = "Nombre comercial del producto", example = "Samsung Galaxy S24 Ultra")
    private String nombre;

    @TextIndexed(weight = 2)
    @Schema(description = "Descripción detallada", example = "Smartphone con IA integrada, 256GB, Titanium Gray.")
    private String descripcion;

    @Min(value = 0, message = "El precio no puede ser negativo")
    @Schema(description = "Precio unitario en CLP", example = "1200000.0")
    private Double precio;

    @PositiveOrZero(message = "El stock no puede ser negativo")
    @Schema(description = "Cantidad disponible en inventario", example = "50")
    private Integer stock;

    @Schema(description = "Categorías asociadas", example = "[\"Tecnología\", \"Celulares\", \"Ofertas\"]")
    private List<String> categorias;

    @Schema(description = "URL de la imagen (generada automáticamente al subir archivo)", example = "https://miservidor.com/uploads/s24.jpg")
    private String imageUrl;
}
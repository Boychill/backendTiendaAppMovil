package com.api.service.catalogo.controller;

import com.api.service.catalogo.model.Product;
import com.api.service.catalogo.repository.ProductRepository;
import com.api.service.catalogo.service.FileUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/catalogo")
@Tag(name = "Productos", description = "Gestión del catálogo, inventario e imágenes.")
public class ProductController {

    private final ProductRepository productRepository;
    private final FileUploadService fileUploadService;

    public ProductController(ProductRepository productRepository, FileUploadService fileUploadService) {
        this.productRepository = productRepository;
        this.fileUploadService = fileUploadService;
    }

    // --- PÚBLICOS (GET) ---

    @GetMapping
    @Operation(summary = "Listar todos los productos", description = "Devuelve el listado completo sin paginación.")
    @ApiResponse(responseCode = "200", description = "Lista recuperada exitosamente")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productRepository.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID")
    @ApiResponse(responseCode = "200", description = "Producto encontrado")
    @ApiResponse(responseCode = "404", description = "Producto no existe", content = @Content)
    public ResponseEntity<Product> getProductById(@PathVariable String id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar productos", description = "Búsqueda de texto completo por nombre o descripción.")
    public ResponseEntity<List<Product>> searchProducts(
            @Parameter(description = "Texto a buscar (ej: 'Samsung')", required = true) @RequestParam("q") String query) {
        return ResponseEntity.ok(productRepository.searchByText(query));
    }

    // --- PROTEGIDOS ---

    @PostMapping(consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    @Operation(summary = "Crear producto con imagen", description = "Requiere rol ADMIN o GESTOR. Sube la imagen y guarda los datos.")
    @ApiResponse(responseCode = "201", description = "Producto creado")
    @ApiResponse(responseCode = "403", description = "No autorizado", content = @Content)
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_GESTOR_INVENTARIO')")
    public ResponseEntity<Product> createProduct(
            @RequestPart("product") @Valid Product product,
            @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {
        if (image != null && !image.isEmpty()) {
            String imageUrl = fileUploadService.uploadFile(image);
            product.setImageUrl(imageUrl);
        }
        product.setId(null);
        Product savedProduct = productRepository.save(product);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar producto completo", description = "Actualiza todos los campos del producto.")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    public ResponseEntity<Product> updateProduct(@PathVariable String id, @Valid @RequestBody Product productDetails) {
        return productRepository.findById(id)
                .map(existingProduct -> {
                    existingProduct.setNombre(productDetails.getNombre());
                    existingProduct.setDescripcion(productDetails.getDescripcion());
                    existingProduct.setPrecio(productDetails.getPrecio());
                    existingProduct.setStock(productDetails.getStock());
                    existingProduct.setCategorias(productDetails.getCategorias());

                    if (productDetails.getImageUrl() != null) {
                        existingProduct.setImageUrl(productDetails.getImageUrl());
                    }
                    return ResponseEntity.ok(productRepository.save(existingProduct));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto")
    @ApiResponse(responseCode = "204", description = "Producto eliminado")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable String id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/stock/reducir/{id}")
    @Operation(summary = "Reducir stock (Compra)", description = "Disminuye la cantidad disponible. Retorna error si no hay suficiente stock.")
    @ApiResponse(responseCode = "200", description = "Stock actualizado")
    @ApiResponse(responseCode = "400", description = "Stock insuficiente", content = @Content)
    @PreAuthorize("isAuthenticated()")
    @Transactional
    public ResponseEntity<String> reduceStock(@PathVariable String id, @RequestParam Integer cantidad) {
        return productRepository.findById(id)
                .map(product -> {
                    if (product.getStock() < cantidad) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Stock insuficiente");
                    }
                    if (cantidad <= 0) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("La cantidad debe ser positiva.");
                    }
                    product.setStock(product.getStock() - cantidad);
                    productRepository.save(product);
                    return ResponseEntity.ok("Stock actualizado");
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Producto no encontrado"));
    }

    @PutMapping("/stock/{id}")
    @Operation(summary = "Ajuste manual de stock", description = "Actualiza directamente la cantidad (Inventario).")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    public ResponseEntity<Product> updateStock(@PathVariable String id, @RequestParam @Min(0) Integer stock) {
        return productRepository.findById(id)
                .map(existingProduct -> {
                    existingProduct.setStock(stock);
                    return ResponseEntity.ok(productRepository.save(existingProduct));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
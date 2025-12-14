package com.api.service.pedidos.controller;

import com.api.service.pedidos.model.Order;
import com.api.service.pedidos.model.OrderStatus;
import com.api.service.pedidos.repository.OrderRepository;
import com.api.service.pedidos.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Gestión de compras, historial y actualización de estados.")
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public OrderController(OrderRepository orderRepository, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Crear pedido", description = "Crea una orden, valida stock en catálogo y descuenta la cantidad. Requiere Token de Cliente.")
    @ApiResponse(responseCode = "201", description = "Pedido creado exitosamente", content = @Content(schema = @Schema(implementation = Order.class)))
    @ApiResponse(responseCode = "400", description = "Error de stock o datos inválidos", content = @Content)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> createOrder(@RequestBody Order order, @AuthenticationPrincipal Jwt jwt) {
        try {
            String userIdString = jwt.getClaim("userId");
            UUID userId = UUID.fromString(userIdString);
            order.setUserId(userId);

            Order savedOrder = orderService.createOrder(order, jwt.getTokenValue());
            return new ResponseEntity<>(savedOrder, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/mis-pedidos")
    @Operation(summary = "Historial personal", description = "Devuelve los pedidos del usuario autenticado.")
    @ApiResponse(responseCode = "200", description = "Historial recuperado")
    @PreAuthorize("hasAnyAuthority('ROLE_CLIENTE', 'ROLE_ADMIN')")
    public ResponseEntity<List<Order>> getMyOrders(@AuthenticationPrincipal Jwt jwt) {
        String userIdString = jwt.getClaim("userId");
        UUID userId = UUID.fromString(userIdString);
        return ResponseEntity.ok(orderRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }

    @GetMapping("/todos")
    @Operation(summary = "Listar todos (Admin)", description = "Ver todos los pedidos del sistema.")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DESPACHADOR')")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderRepository.findAllByOrderByCreatedAtDesc());
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado", description = "Avanzar el flujo del pedido (ej. de PENDIENTE a ENVIADO).")
    @ApiResponse(responseCode = "200", description = "Estado actualizado")
    @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DESPACHADOR')")
    public ResponseEntity<Order> updateStatus(@PathVariable UUID id, @RequestParam OrderStatus status) {
        try {
            Order updatedOrder = orderService.updateOrderStatus(id, status);
            return ResponseEntity.ok(updatedOrder);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
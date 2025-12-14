package com.api.service.pedidos.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Estados posibles del flujo de un pedido.")
public enum OrderStatus {
    @Schema(description = "El pedido fue creado pero no procesado")
    PENDIENTE,

    @Schema(description = "El pago fue confirmado exitosamente")
    PAGADO,

    @Schema(description = "El pedido salió de bodega hacia la dirección")
    ENVIADO,

    @Schema(description = "El cliente recibió el producto")
    ENTREGADO,

    @Schema(description = "Pedido anulado por el usuario o administrador")
    CANCELADO
}
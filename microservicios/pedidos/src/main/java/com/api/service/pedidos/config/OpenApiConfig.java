package com.api.service.pedidos.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(title = "API de Pedidos (Order Service)", version = "1.0", description = "Microservicio encargado de la creación, seguimiento y gestión de estados de los pedidos.", contact = @Contact(name = "Equipo Backend", email = "soporte@tienda.com")),
        // Candado global para no ponerlo en cada endpoint
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT", description = "Pegue aquí el token JWT de acceso.")
public class OpenApiConfig {
}
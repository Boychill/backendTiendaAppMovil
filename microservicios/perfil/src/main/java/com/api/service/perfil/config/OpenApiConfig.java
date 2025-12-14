package com.api.service.perfil.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(title = "API de Perfil (Profile Service)", version = "1.0", description = "Gestión de información personal y libreta de direcciones de usuarios.", contact = @Contact(name = "Soporte Tienda", email = "soporte@tienda.com")),
        // Aplica seguridad JWT a toda la API
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT", description = "Pegue su token de acceso aquí.")
public class OpenApiConfig {
}
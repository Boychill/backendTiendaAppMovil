package com.api.service.auth.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(title = "API de Autenticación (Auth Service)", version = "1.0.0", description = "Microservicio encargado del registro de usuarios, inicio de sesión y validación de tokens JWT.", contact = @Contact(name = "Soporte Tienda", email = "soporte@tienda.com")),
                // Esto aplica el candado de seguridad a toda la API por defecto
                security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT", description = "Ingrese el token JWT obtenido en el endpoint /login")
public class OpenApiConfig {
}
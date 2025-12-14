package com.api.service.perfil.config; // <--- Paquete actualizado

import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        // 1. Extraer Rol (ej. "ADMIN" -> "ROLE_ADMIN")
        String role = jwt.getClaim("role");
        if (role != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
        }

        // 2. Extraer UserId para usarlo en la lógica de negocio
        String userIdString = jwt.getClaim("userId");

        Map<String, Object> claims = new HashMap<>(jwt.getClaims());
        if (userIdString != null) {
            claims.put("userIdUUID", UUID.fromString(userIdString));
        }

        return new JwtAuthenticationToken(jwt, authorities, jwt.getSubject());
    }
}
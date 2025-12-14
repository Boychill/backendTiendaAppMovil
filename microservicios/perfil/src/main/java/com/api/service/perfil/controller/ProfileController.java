package com.api.service.perfil.controller;

import com.api.service.perfil.model.entity.Address;
import com.api.service.perfil.model.entity.UserProfile;
import com.api.service.perfil.model.dto.ProfileUpdateRequest;
import com.api.service.perfil.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/perfil")
@Tag(name = "Perfil de Usuario", description = "Gestión de datos personales y libreta de direcciones.")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/mi-perfil")
    @Operation(summary = "Ver perfil actual", description = "Recupera la información del usuario autenticado basado en su Token.")
    @ApiResponse(responseCode = "200", description = "Perfil encontrado")
    @ApiResponse(responseCode = "404", description = "Perfil no existe (Error interno)", content = @Content)
    public ResponseEntity<UserProfile> getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        UserProfile profile = profileService.getProfile(userId);
        if (profile == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/actualizar")
    @Operation(summary = "Actualizar datos", description = "Modifica nombre, apellido o teléfono.")
    @ApiResponse(responseCode = "200", description = "Datos actualizados exitosamente")
    public ResponseEntity<UserProfile> updateProfile(
            @RequestBody ProfileUpdateRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        String email = jwt.getClaim("sub");
        return ResponseEntity.ok(profileService.updateProfileData(userId, request, email));
    }

    @PostMapping("/direcciones")
    @Operation(summary = "Agregar dirección", description = "Añade una nueva dirección a la libreta del usuario.")
    @ApiResponse(responseCode = "200", description = "Dirección guardada")
    public ResponseEntity<Address> addAddress(@RequestBody Address address, @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        String email = jwt.getClaim("sub");
        return ResponseEntity.ok(profileService.addAddressToUser(userId, address, email));
    }

    @DeleteMapping("/direcciones/{id}")
    @Operation(summary = "Eliminar dirección")
    @ApiResponse(responseCode = "204", description = "Dirección eliminada")
    @ApiResponse(responseCode = "400", description = "Dirección no pertenece al usuario", content = @Content)
    public ResponseEntity<Void> deleteAddress(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        try {
            profileService.deleteAddress(userId, id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/direcciones/{id}")
    @Operation(summary = "Editar dirección")
    @ApiResponse(responseCode = "200", description = "Dirección actualizada")
    @ApiResponse(responseCode = "400", description = "Error de validación o permisos", content = @Content)
    public ResponseEntity<Address> updateAddress(
            @PathVariable Long id,
            @RequestBody Address address,
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        try {
            return ResponseEntity.ok(profileService.updateAddress(userId, id, address));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
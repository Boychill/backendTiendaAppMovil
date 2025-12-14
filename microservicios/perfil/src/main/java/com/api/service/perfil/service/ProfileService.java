package com.api.service.perfil.service;

import com.api.service.perfil.model.dto.ProfileUpdateRequest;
import com.api.service.perfil.model.entity.Address;
import com.api.service.perfil.model.entity.UserProfile;
import com.api.service.perfil.repository.AddressRepository;
import com.api.service.perfil.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProfileService {

    private final UserProfileRepository userProfileRepository;
    private final AddressRepository addressRepository;

    public ProfileService(UserProfileRepository userProfileRepository, AddressRepository addressRepository) {
        this.userProfileRepository = userProfileRepository;
        this.addressRepository = addressRepository;
    }

    public UserProfile getProfile(UUID userId) {
        return userProfileRepository.findById(userId).orElse(null);
    }

    @Transactional
    public UserProfile updateProfileData(UUID userId, ProfileUpdateRequest request, String emailFromToken) {
        return userProfileRepository.findById(userId)
                .map(existingProfile -> {
                    if (request.getNombre() != null)
                        existingProfile.setNombre(request.getNombre());
                    if (request.getApellido() != null)
                        existingProfile.setApellido(request.getApellido());
                    if (request.getTelefono() != null)
                        existingProfile.setTelefono(request.getTelefono());
                    existingProfile.setEmail(emailFromToken);
                    return userProfileRepository.save(existingProfile);
                })
                .orElseGet(() -> {
                    UserProfile newProfile = UserProfile.builder()
                            .userId(userId)
                            .email(emailFromToken)
                            .nombre(request.getNombre())
                            .apellido(request.getApellido())
                            .telefono(request.getTelefono())
                            .build();
                    return userProfileRepository.save(newProfile);
                });
    }

    @Transactional
    public Address addAddressToUser(UUID userId, Address address, String emailDefault) {
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseGet(() -> {
                    UserProfile newProfile = UserProfile.builder()
                            .userId(userId)
                            .email(emailDefault)
                            .build();
                    return userProfileRepository.save(newProfile);
                });

        address.setUserProfile(profile);
        return addressRepository.save(address);
    }

    // --- NUEVO: ELIMINAR DIRECCIÓN ---
    @Transactional
    public void deleteAddress(UUID userId, Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Dirección no encontrada"));

        // SEGURIDAD: Verificar que la dirección pertenezca al usuario
        if (!address.getUserProfile().getUserId().equals(userId)) {
            throw new RuntimeException("No tienes permiso para eliminar esta dirección");
        }

        addressRepository.delete(address);
    }

    // --- NUEVO: EDITAR DIRECCIÓN ---
    @Transactional
    public Address updateAddress(UUID userId, Long addressId, Address nuevaInfo) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Dirección no encontrada"));

        if (!address.getUserProfile().getUserId().equals(userId)) {
            throw new RuntimeException("No tienes permiso para editar esta dirección");
        }

        // Actualizamos campos
        address.setAlias(nuevaInfo.getAlias());
        address.setCalle(nuevaInfo.getCalle());
        address.setNumero(nuevaInfo.getNumero());
        address.setComuna(nuevaInfo.getComuna());

        // Si vienen coordenadas nuevas, las actualizamos
        if (nuevaInfo.getLatitud() != null && nuevaInfo.getLongitud() != null) {
            address.setLatitud(nuevaInfo.getLatitud());
            address.setLongitud(nuevaInfo.getLongitud());
        }

        return addressRepository.save(address);
    }
}
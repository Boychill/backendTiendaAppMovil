package com.api.service.perfil.repository;

import com.api.service.perfil.model.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    // JpaRepository ya trae findById, save, delete, etc.
}
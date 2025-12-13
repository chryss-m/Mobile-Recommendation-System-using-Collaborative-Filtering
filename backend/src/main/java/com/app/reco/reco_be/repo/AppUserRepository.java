package com.app.reco.reco_be.repo;

import com.app.reco.reco_be.entity.AppUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUserEntity, UUID> {

    //used at login
    Optional<AppUserEntity> findByUsername(String username);

    //check if the username already exists  --> no two users with same username
    boolean existsByUsername(String username);
}

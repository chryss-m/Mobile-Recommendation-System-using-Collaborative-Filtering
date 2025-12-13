package com.app.reco.reco_be.service;

import com.app.reco.reco_be.entity.AppUserEntity;
import com.app.reco.reco_be.repo.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//used for registering and logging in users
@Service
public class UserService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private String normalizeUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("Username is required");
        }
        String normalized = username.trim().toLowerCase();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        return normalized;
    }

    //Register new user
    @Transactional
    public AppUserEntity register(String username, String rawPassword) {
        String normalized = normalizeUsername(username);

        if (rawPassword == null || rawPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        if (userRepository.existsByUsername(normalized)) {
            throw new IllegalArgumentException("Username already exists");
        }

        AppUserEntity user = new AppUserEntity();
        user.setUsername(normalized);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));

        return userRepository.save(user);
    }

    public AppUserEntity login(String username, String rawPassword) {
        String normalized = normalizeUsername(username);

        AppUserEntity user = userRepository.findByUsername(normalized)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return user;
    }
}

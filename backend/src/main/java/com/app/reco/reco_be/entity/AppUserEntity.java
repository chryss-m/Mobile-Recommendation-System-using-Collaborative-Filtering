package com.app.reco.reco_be.entity;

import jakarta.persistence.*;
import java.util.UUID;

//entity representing application user --> username, hashed password
@Entity
@Table(
        name = "app_user",
        schema = "public",
        uniqueConstraints = @UniqueConstraint(name = "uk_app_user_username", columnNames = {"username"}),      //not two users with same username
        indexes = {
                @Index(name = "idx_app_user_username", columnList = "username")
        }
)

public class AppUserEntity {

    public AppUserEntity() {}

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "username", nullable = false, length = 64)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;     //hashed password, not plain text, no raw password


    //getters--setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
}

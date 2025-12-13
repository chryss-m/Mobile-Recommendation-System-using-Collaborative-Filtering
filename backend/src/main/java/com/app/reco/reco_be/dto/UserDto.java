package com.app.reco.reco_be.dto;

import com.app.reco.reco_be.entity.AppUserEntity;

import java.util.UUID;

//dto for user data transfer object --> id and username
public class UserDto {

    private UUID id;
    private String username;

    public UserDto(UUID id, String username) {
        this.id = id;
        this.username = username;
    }

    public static UserDto fromEntity(AppUserEntity entity) {
        return new UserDto(entity.getId(), entity.getUsername());
    }

    //getters--setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}

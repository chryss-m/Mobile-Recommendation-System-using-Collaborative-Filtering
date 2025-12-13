package com.chrysoula.front_thesis.log_reg_model;

import java.util.UUID;

//dto representing a user returned by the backend
public class UserDto {
    private final UUID id;
    private final String username;

    public UserDto(UUID id, String username) {
        this.id=id;
        this.username=username;
    }

    public UUID getId() { return id; }
    public String getUsername() { return username; }
}

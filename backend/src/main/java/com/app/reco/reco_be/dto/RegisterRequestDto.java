package com.app.reco.reco_be.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//dto for user registration request --> username and password
public class RegisterRequestDto {

    @NotBlank
    @Size(min = 3, max = 64, message = "Username must be 3–64 characters")

    private String username;

    @NotBlank
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    public RegisterRequestDto() {}

    //getters--setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

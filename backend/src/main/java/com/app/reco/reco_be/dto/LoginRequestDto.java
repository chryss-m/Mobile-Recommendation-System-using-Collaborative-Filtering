package com.app.reco.reco_be.dto;

import jakarta.validation.constraints.NotBlank;

//dto for user login request --> username and password
public class LoginRequestDto {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    public LoginRequestDto() {}

    //getters--setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

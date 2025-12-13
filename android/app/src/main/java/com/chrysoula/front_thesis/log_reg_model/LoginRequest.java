package com.chrysoula.front_thesis.log_reg_model;

//dto used for login request --> when the user tries to login this object is sent to the backend
public class LoginRequest {
    private final String username;
    private final String password;

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
}

package com.chrysoula.front_thesis.log_reg_model;

//request dto used for register request --> when the user tries to register this object is sent to the backend
public class RegisterRequest {
    private final String username;
    private final String password;

    public RegisterRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
}

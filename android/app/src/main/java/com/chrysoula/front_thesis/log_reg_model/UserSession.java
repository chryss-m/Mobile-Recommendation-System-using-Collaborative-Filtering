package com.chrysoula.front_thesis.log_reg_model;

import java.util.UUID;


//in memory representation of the logged in user
public class UserSession {

    private static UserDto currentUser;

    public static void setUser(UserDto user) {
        currentUser = user;
    }

    public static UserDto getUser() {
        return currentUser;
    }

    public static UUID getUserId() {
        return currentUser != null ? currentUser.getId() : null;
    }

    public static void clear() {
        currentUser = null;
    }
}

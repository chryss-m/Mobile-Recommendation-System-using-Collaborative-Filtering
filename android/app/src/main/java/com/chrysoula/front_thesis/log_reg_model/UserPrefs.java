package com.chrysoula.front_thesis.log_reg_model;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.UUID;

//persists the logged in user using shared preferences
public class UserPrefs {

    private static final String PREF_NAME = "user_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";

    //saves the user in shared preferences
    public static void saveUser(Context context, UserDto user) {
        if (user == null || user.getId() == null) {
            return;
        }

        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit()
                .putString(KEY_USER_ID, user.getId().toString())
                .putString(KEY_USERNAME, user.getUsername())
                .apply();
    }

    //loads the user from shared preferences
    public static UserDto loadUser(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        String idStr = sp.getString(KEY_USER_ID, null);
        String username = sp.getString(KEY_USERNAME, null);

        if (idStr == null || username == null) {
            return null;
        }

        try {
            UUID id = UUID.fromString(idStr);
            return new UserDto(id, username);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    //clears all stored user data (logout)
    public static void clearUser(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        sp.edit().clear().apply();
    }
}

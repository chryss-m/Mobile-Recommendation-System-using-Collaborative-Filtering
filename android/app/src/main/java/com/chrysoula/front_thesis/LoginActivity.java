package com.chrysoula.front_thesis;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.chrysoula.front_thesis.log_reg_model.LoginRequest;
import com.chrysoula.front_thesis.log_reg_model.UserDto;
import com.chrysoula.front_thesis.log_reg_model.UserPrefs;
import com.chrysoula.front_thesis.log_reg_model.UserSession;
import com.chrysoula.front_thesis.net.ApiClient;
import com.chrysoula.front_thesis.net.ApiService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

//login screen of the app --> username+password, validation
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private MaterialButton btnLogin;
    private TextView GoToRegister;
    private MaterialCheckBox cbKeepLoggedIn;  //check box to allow the user to stay logged in

    private ApiService apiService;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        GoToRegister = findViewById(R.id.tvGoToRegister);
        cbKeepLoggedIn = findViewById(R.id.cbKeepLoggedIn);

        apiService = ApiClient.get();   //get api service instant from api client


        GoToRegister.setOnClickListener(v -> {

            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        btnLogin.setOnClickListener(v -> {

            String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (!validateInput(username, password)) {
                return;
            }

            doLogin(username, password);
        });

        autoLoginIfPossible();
    }


    //if there is a user in prefs (already logged in) go to the main activity
    private void autoLoginIfPossible() {

        UserDto stored = UserPrefs.loadUser(this);
        if (stored != null) {
            UserSession.setUser(stored);

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private boolean validateInput(String username, String password) {

        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username is required");
            etUsername.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            etPassword.setError("At least 6 characters");
            etPassword.requestFocus();
            return false;
        }

        return true;
    }

    private void doLogin(String username, String password) {

        LoginRequest request = new LoginRequest(username, password);

        apiService.login(request).enqueue(new Callback<UserDto>() {

            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {

                if (response.isSuccessful() && response.body() != null) {
                    UserDto user = response.body();

                    UserSession.setUser(user);

                    if (cbKeepLoggedIn != null && cbKeepLoggedIn.isChecked()) {
                        UserPrefs.saveUser(LoginActivity.this, user);
                    }
                    else {

                        UserPrefs.clearUser(LoginActivity.this);
                    }

                    Toast.makeText(LoginActivity.this, "Welcome " + user.getUsername(), Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();

                }
                else {

                    int code = response.code();

                    if (code == 401) {
                        Toast.makeText(LoginActivity.this,
                                "Wrong username or password.",
                                Toast.LENGTH_SHORT).show();
                    }
                    else if (code == 400) {

                        Toast.makeText(LoginActivity.this,
                                "Invalid input.",
                                Toast.LENGTH_SHORT).show();
                    }
                    else {
                        Toast.makeText(LoginActivity.this, "Login failed: " + code, Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

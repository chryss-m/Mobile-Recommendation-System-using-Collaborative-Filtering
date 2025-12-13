package com.chrysoula.front_thesis;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.chrysoula.front_thesis.log_reg_model.RegisterRequest;
import com.chrysoula.front_thesis.log_reg_model.UserDto;
import com.chrysoula.front_thesis.net.ApiClient;
import com.chrysoula.front_thesis.net.ApiService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText Name;
    private TextInputEditText RegPassword;
    private TextInputEditText ConfirmPassword;
    private MaterialButton btnRegister;
    private TextView tvGoToLogin;

    private ApiService apiService;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_register);

        Name = findViewById(R.id.etName);
        RegPassword = findViewById(R.id.etRegPassword);
        ConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        apiService = ApiClient.get();

        tvGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);

            startActivity(intent);
            finish();
        });

        btnRegister.setOnClickListener(v -> {

            String name = Name.getText() != null ? Name.getText().toString().trim() : "";
            String password = RegPassword.getText() != null ? RegPassword.getText().toString().trim() : "";
            String confirmPassword = ConfirmPassword.getText() != null ? ConfirmPassword.getText().toString().trim() : "";

            if (!validateInput(name, password, confirmPassword)) {
                return;
            }

            String username = name;

            doRegister(username, password);
        });
    }

    //client side validation aligned with backend
    private boolean validateInput(String name, String password, String confirmPassword) {

        if (TextUtils.isEmpty(name)) {
            Name.setError("Name is required");
            Name.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            RegPassword.setError("Password is required");
            RegPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            RegPassword.setError("At least 6 characters");
            RegPassword.requestFocus();
            return false;
        }

        if (!password.equals(confirmPassword)) {
            ConfirmPassword.setError("Passwords do not match");
            ConfirmPassword.requestFocus();
            return false;
        }

        return true;
    }


    private void doRegister(String username, String password) {
        RegisterRequest request = new RegisterRequest(username, password);

        apiService.register(request).enqueue(new Callback<UserDto>() {

            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {

                if (response.isSuccessful() && response.body() != null) {

                    UserDto user = response.body();
                    Toast.makeText(RegisterActivity.this, "User created: " + user.getUsername(), Toast.LENGTH_SHORT).show();

                    //after registering, go to login
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();

                }
                else {

                    int code = response.code();
                    if (code == 409) {

                        Toast.makeText(RegisterActivity.this,
                                "Username already in use.",
                                Toast.LENGTH_SHORT).show();

                    }
                    else if (code == 400) {

                        //validation error in backend side
                        Toast.makeText(RegisterActivity.this,
                                "Wrong input, please check.",
                                Toast.LENGTH_SHORT).show();
                    }
                    else {
                        Toast.makeText(RegisterActivity.this,
                                "Register failed: " + code,
                                Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {
                Toast.makeText(RegisterActivity.this,
                        "Network error: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}

package com.chrysoula.front_thesis;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.chrysoula.front_thesis.log_reg_model.UserDto;
import com.chrysoula.front_thesis.log_reg_model.UserPrefs;
import com.chrysoula.front_thesis.log_reg_model.UserSession;
import com.chrysoula.front_thesis.quiz.QuizActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!ensureLoggedIn()) {
            return;
        }

        setContentView(R.layout.activity_main);

        View btnStart = findViewById(R.id.btnStart);
        View btnLogout = findViewById(R.id.btnLogout);

        //start quiz with the button
        btnStart.setOnClickListener(v -> {

            Intent intent = new Intent(MainActivity.this, QuizActivity.class);
            startActivity(intent);

            overridePendingTransition(R.anim.slide_in_right, R.anim.fade_out);
        });

        btnLogout.setOnClickListener(v -> performLogout());
    }


    private boolean ensureLoggedIn() {
        //check if user is logged in
        UserDto user = UserSession.getUser();
        if (user != null) {
            return true;
        }

        //try to load from keep me logged
        user = UserPrefs.loadUser(this);
        if (user != null) {
            UserSession.setUser(user);
            return true;
        }

       //no user found --> go to login activity
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
        return false;
    }


    private void performLogout() {
        UserSession.clear();
        UserPrefs.clearUser(this);

        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

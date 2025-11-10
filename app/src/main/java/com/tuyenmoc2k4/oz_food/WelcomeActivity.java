package com.tuyenmoc2k4.oz_food;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.tuyenmoc2k4.oz_food.utils.SessionManager;

public class WelcomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Check if user is already logged in
        SessionManager sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            // User is logged in, go directly to HomeActivity
            Intent i = new Intent(WelcomeActivity.this, HomeActivity.class);
            startActivity(i);
            finish();
            return;
        }
        
        setContentView(R.layout.activity_welcome);

        MaterialButton startButton = findViewById(R.id.btnStart);
        startButton.setOnClickListener(v -> {
            Intent i = new Intent(WelcomeActivity.this, LoginActivity.class);
            startActivity(i);
            finish();
        });
    }
}

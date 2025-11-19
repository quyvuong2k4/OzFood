package com.tuyenmoc2k4.oz_food;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.tuyenmoc2k4.oz_food.models.ErrorResponse;
import com.tuyenmoc2k4.oz_food.models.LoginRequest;
import com.tuyenmoc2k4.oz_food.models.LoginResponse;
import com.tuyenmoc2k4.oz_food.utils.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvForgotPassword, tvRegister;
    private ImageButton btnBack;
    private ProgressBar progressBar;
    private ApiService apiService;
    private SessionManager sessionManager;
    private MaterialButton btnGuest;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Init views
        btnBack = findViewById(R.id.btnBack);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister = findViewById(R.id.tvRegister);
        progressBar = findViewById(R.id.progressBar);
        btnGuest = findViewById(R.id.btnGuest);

        // Init API service and SessionManager
        apiService = ApiClient.getClient().create(ApiService.class);
        sessionManager = new SessionManager(this);

        // Get email from intent (if coming from Register)
        String emailFromRegister = getIntent().getStringExtra("email");
        if (emailFromRegister != null && !emailFromRegister.isEmpty()) {
            etEmail.setText(emailFromRegister);
            etPassword.requestFocus();
        }

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Login button
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            
            // Validation
            if (email.isEmpty()) {
                etEmail.setError("Vui lòng nhập email");
                etEmail.requestFocus();
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Email không hợp lệ");
                etEmail.requestFocus();
                return;
            }
            if (password.isEmpty()) {
                etPassword.setError("Vui lòng nhập mật khẩu");
                etPassword.requestFocus();
                return;
            }
            
            // Call API
            loginUser(email, password);
        });

        // Forgot password
        tvForgotPassword.setOnClickListener(v -> {
            // TODO: Navigate to forgot password screen
        });

        // Register
        tvRegister.setOnClickListener(v -> {
            Intent i = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(i);
        });

        // Continue as Guest
        if (btnGuest != null) {
            btnGuest.setOnClickListener(v -> {
                sessionManager.createGuestSession();
                Toast.makeText(LoginActivity.this, "Bạn đang dùng với tư cách khách", Toast.LENGTH_SHORT).show();
                Intent i = new Intent(LoginActivity.this, HomeActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            });
        }
    }

    private void loginUser(String email, String password) {
        // Show loading
        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        // Create request
        LoginRequest request = new LoginRequest(email, password);

        // Call API
        Call<LoginResponse> call = apiService.userLogin(request);
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    // Success
                    LoginResponse loginResponse = response.body();
                    LoginResponse.User user = loginResponse.getUser();
                    
                    // Save session
                    sessionManager.createLoginSession(
                            loginResponse.getToken(),
                            user.get_id(),
                            user.getFullname(),
                            user.getEmail(),
                            user.getPhone() != null ? user.getPhone() : "",
                            user.getRole()
                    );
                    
                    Toast.makeText(LoginActivity.this, 
                            "Đăng nhập thành công! Chào " + user.getFullname(), 
                            Toast.LENGTH_SHORT).show();
                    
                    // Navigate to HomeActivity
                    Intent i = new Intent(LoginActivity.this, HomeActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                } else {
                    // Error response
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Gson gson = new Gson();
                            ErrorResponse errorResponse = gson.fromJson(errorBody, ErrorResponse.class);
                            Toast.makeText(LoginActivity.this, 
                                    errorResponse.getMessage(), 
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(LoginActivity.this, 
                                    "Đăng nhập thất bại", 
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(LoginActivity.this, 
                                "Lỗi: " + e.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
                
                Toast.makeText(LoginActivity.this, 
                        "Lỗi kết nối: " + t.getMessage(), 
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}

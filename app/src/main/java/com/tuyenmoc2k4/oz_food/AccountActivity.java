package com.tuyenmoc2k4.oz_food;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.tuyenmoc2k4.oz_food.utils.SessionManager;

public class AccountActivity extends AppCompatActivity {
    private BottomNavigationView bottomNav;
    private SessionManager sessionManager;
    private TextView tvUserName, tvUserEmail;
    private View cardGuestPrompt;
    private View rowEditProfile, rowAddress, rowFavorites, rowPayment, rowNotifications, rowSupport, rowSettings;
    private View btnLogin, btnRegister, btnExitGuest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        sessionManager = new SessionManager(this);

        bottomNav = findViewById(R.id.bottomNav);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        cardGuestPrompt = findViewById(R.id.cardGuestPrompt);
        rowEditProfile = findViewById(R.id.rowEditProfile);
        rowAddress = findViewById(R.id.rowAddress);
        rowFavorites = findViewById(R.id.rowFavorites);
        rowPayment = findViewById(R.id.rowPayment);
        rowNotifications = findViewById(R.id.rowNotifications);
        rowSupport = findViewById(R.id.rowSupport);
        rowSettings = findViewById(R.id.rowSettings);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnExitGuest = findViewById(R.id.btnExitGuest);

        bottomNav.setSelectedItemId(R.id.nav_account);

        applySessionUI();

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> startActivity(new Intent(AccountActivity.this, LoginActivity.class)));
        }
        if (btnRegister != null) {
            btnRegister.setOnClickListener(v -> startActivity(new Intent(AccountActivity.this, RegisterActivity.class)));
        }
        if (btnExitGuest != null) {
            btnExitGuest.setOnClickListener(v -> {
                if (sessionManager.isGuest()) {
                    Intent i = new Intent(AccountActivity.this, WelcomeActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                } else {
                    sessionManager.logout();
                    Intent i = new Intent(AccountActivity.this, WelcomeActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                }
            });
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_orders) {
                startActivity(new Intent(this, OrdersActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_account) {
                return true;
            }
            return false;
        });
    }

    private void applySessionUI() {
        boolean isGuest = sessionManager.isGuest() || !sessionManager.isLoggedIn();
        if (isGuest) {
            tvUserName.setText("Khách");
            tvUserEmail.setText("Chế độ khách");
            if (cardGuestPrompt != null) cardGuestPrompt.setVisibility(View.VISIBLE);
            if (btnExitGuest != null) ((TextView)((Button)btnExitGuest)).setText("Thoát chế độ khách");
            setRowEnabled(rowEditProfile, false);
            setRowEnabled(rowAddress, false);
            setRowEnabled(rowPayment, false);
            // allow favorites, notifications, support, settings
            setRowEnabled(rowFavorites, true);
            setRowEnabled(rowNotifications, true);
            setRowEnabled(rowSupport, true);
            setRowEnabled(rowSettings, true);
        } else {
            String name = sessionManager.getUserName();
            String email = sessionManager.getUserEmail();
            if (name == null || name.isEmpty()) name = "Người dùng";
            tvUserName.setText(name);
            tvUserEmail.setText(email != null ? email : "");
            if (cardGuestPrompt != null) cardGuestPrompt.setVisibility(View.GONE);
            if (btnExitGuest != null) ((TextView)((Button)btnExitGuest)).setText("Đăng xuất");
            setRowEnabled(rowEditProfile, true);
            setRowEnabled(rowAddress, true);
            setRowEnabled(rowPayment, true);
            setRowEnabled(rowFavorites, true);
            setRowEnabled(rowNotifications, true);
            setRowEnabled(rowSupport, true);
            setRowEnabled(rowSettings, true);
        }

        // Optionally set simple navigation for available rows
        if (rowFavorites != null) rowFavorites.setOnClickListener(v -> startActivity(new Intent(this, FavoritesActivity.class)));
    }

    private void setRowEnabled(View row, boolean enabled) {
        if (row == null) return;
        row.setEnabled(enabled);
        row.setClickable(enabled);
        row.setAlpha(enabled ? 1f : 0.4f);
    }
}

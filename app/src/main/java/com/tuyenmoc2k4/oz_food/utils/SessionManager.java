package com.tuyenmoc2k4.oz_food.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "OzFoodSession";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_PHONE = "user_phone";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_IS_GUEST = "is_guest";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    // Save login session
    public void createLoginSession(String token, String userId, String userName, String email, String phone, String role) {
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_USER_NAME, userName);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_PHONE, phone);
        editor.putString(KEY_USER_ROLE, role);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putBoolean(KEY_IS_GUEST, false);
        editor.apply();
    }

    // Create a guest session
    public void createGuestSession() {
        editor.remove(KEY_TOKEN);
        editor.remove(KEY_USER_ID);
        editor.remove(KEY_USER_NAME);
        editor.remove(KEY_USER_EMAIL);
        editor.remove(KEY_USER_PHONE);
        editor.putString(KEY_USER_ROLE, "guest");
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.putBoolean(KEY_IS_GUEST, true);
        editor.apply();
    }

    // Check if user is logged in
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Check if current session is guest
    public boolean isGuest() {
        return pref.getBoolean(KEY_IS_GUEST, false);
    }

    // Get token
    public String getToken() {
        return pref.getString(KEY_TOKEN, null);
    }

    // Get user ID
    public String getUserId() {
        return pref.getString(KEY_USER_ID, null);
    }

    // Get user name
    public String getUserName() {
        return pref.getString(KEY_USER_NAME, null);
    }

    // Get user email
    public String getUserEmail() {
        return pref.getString(KEY_USER_EMAIL, null);
    }

    // Get user phone
    public String getUserPhone() {
        return pref.getString(KEY_USER_PHONE, null);
    }

    // Get user role
    public String getUserRole() {
        return pref.getString(KEY_USER_ROLE, "user");
    }

    // Get Bearer token format
    public String getBearerToken() {
        String token = getToken();
        return token != null ? "Bearer " + token : null;
    }

    // Logout user
    public void logout() {
        editor.clear();
        editor.apply();
    }
}

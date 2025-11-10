package com.tuyenmoc2k4.oz_food.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tuyenmoc2k4.oz_food.models.Food;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoriteManager {
    private static final String PREF_NAME = "FavoritePrefs";
    private static final String KEY_FAVORITES = "favorite_foods";
    
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Gson gson;
    
    public FavoriteManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
        gson = new Gson();
    }
    
    // Add food to favorites
    public void addFavorite(Food food) {
        List<Food> favorites = getFavorites();
        
        // Check if already exists
        boolean exists = false;
        for (Food f : favorites) {
            if (f.get_id().equals(food.get_id())) {
                exists = true;
                break;
            }
        }
        
        if (!exists) {
            favorites.add(food);
            saveFavorites(favorites);
        }
    }
    
    // Remove food from favorites
    public void removeFavorite(String foodId) {
        List<Food> favorites = getFavorites();
        favorites.removeIf(food -> food.get_id().equals(foodId));
        saveFavorites(favorites);
    }
    
    // Toggle favorite status
    public boolean toggleFavorite(Food food) {
        if (isFavorite(food.get_id())) {
            removeFavorite(food.get_id());
            return false;
        } else {
            addFavorite(food);
            return true;
        }
    }
    
    // Check if food is favorite
    public boolean isFavorite(String foodId) {
        List<Food> favorites = getFavorites();
        for (Food food : favorites) {
            if (food.get_id().equals(foodId)) {
                return true;
            }
        }
        return false;
    }
    
    // Get all favorites
    public List<Food> getFavorites() {
        String json = pref.getString(KEY_FAVORITES, null);
        if (json != null) {
            Type type = new TypeToken<List<Food>>(){}.getType();
            return gson.fromJson(json, type);
        }
        return new ArrayList<>();
    }
    
    // Save favorites to SharedPreferences
    private void saveFavorites(List<Food> favorites) {
        String json = gson.toJson(favorites);
        editor.putString(KEY_FAVORITES, json);
        editor.apply();
    }
    
    // Clear all favorites
    public void clearFavorites() {
        editor.clear();
        editor.apply();
    }
    
    // Get favorite count
    public int getFavoriteCount() {
        return getFavorites().size();
    }
}

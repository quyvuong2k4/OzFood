package com.tuyenmoc2k4.oz_food;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.tuyenmoc2k4.oz_food.adapters.FoodAdapter;
import com.tuyenmoc2k4.oz_food.models.Food;
import com.tuyenmoc2k4.oz_food.utils.FavoriteManager;

import java.util.List;

public class FavoritesActivity extends AppCompatActivity implements FoodAdapter.OnFoodClickListener {
    private BottomNavigationView bottomNav;
    private RecyclerView rvFavorites;
    private TextView tvEmptyMessage;
    private FoodAdapter foodAdapter;
    private FavoriteManager favoriteManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);
        
        // Init FavoriteManager
        favoriteManager = new FavoriteManager(this);
        
        // Init views
        rvFavorites = findViewById(R.id.rvFavorites);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);

        // Setup RecyclerView
        foodAdapter = new FoodAdapter(this, favoriteManager);
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        rvFavorites.setAdapter(foodAdapter);
        
        // Load favorites
        loadFavorites();
        
        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_favorites);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                return true;
            } else if (itemId == R.id.nav_orders) {
                startActivity(new Intent(this, OrdersActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_account) {
                startActivity(new Intent(this, AccountActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }
    
    private void loadFavorites() {
        List<Food> favorites = favoriteManager.getFavorites();
        foodAdapter.setFoodList(favorites);
        
        if (favorites.isEmpty()) {
            rvFavorites.setVisibility(android.view.View.GONE);
            tvEmptyMessage.setVisibility(android.view.View.VISIBLE);
        } else {
            rvFavorites.setVisibility(android.view.View.VISIBLE);
            tvEmptyMessage.setVisibility(android.view.View.GONE);
        }
    }

    @Override
    public void onFoodClick(Food food) {
        Toast.makeText(this, "Clicked: " + food.getName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onFavoriteClick(Food food) {
        // Reload favorites after toggle
        loadFavorites();
        Toast.makeText(this, "Đã xóa " + food.getName() + " khỏi yêu thích", Toast.LENGTH_SHORT).show();
    }
}

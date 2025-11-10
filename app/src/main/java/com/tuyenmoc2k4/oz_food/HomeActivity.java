package com.tuyenmoc2k4.oz_food;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.tuyenmoc2k4.oz_food.adapters.FoodAdapter;
import com.tuyenmoc2k4.oz_food.models.Food;
import com.tuyenmoc2k4.oz_food.utils.FavoriteManager;
import com.tuyenmoc2k4.oz_food.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity implements FoodAdapter.OnFoodClickListener {
    private SessionManager sessionManager;
    private FavoriteManager favoriteManager;
    private ApiService apiService;
    private TextView tvUserName, tvLocation, tvFoodCount;
    private EditText etSearch;
    private ImageView ivNotification, ivCart, ivAvatar;
    private BottomNavigationView bottomNav;
    private RecyclerView rvFoods;
    private ProgressBar progressBar;
    private FoodAdapter foodAdapter;
    private LinearLayout categoryAll, categoryBurger, categoryPizza, categorySushi;
    private String selectedCategoryId = null;
    private List<Food> allFoods = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Init SessionManager and FavoriteManager
        sessionManager = new SessionManager(this);
        favoriteManager = new FavoriteManager(this);

        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            Intent i = new Intent(HomeActivity.this, LoginActivity.class);
            startActivity(i);
            finish();
            return;
        }

        // Init views
        tvUserName = findViewById(R.id.tvUserName);
        tvLocation = findViewById(R.id.tvLocation);
        tvFoodCount = findViewById(R.id.tvFoodCount);
        etSearch = findViewById(R.id.etSearch);
        ivNotification = findViewById(R.id.ivNotification);
        ivCart = findViewById(R.id.ivCart);
        ivAvatar = findViewById(R.id.ivAvatar);
        bottomNav = findViewById(R.id.bottomNav);
        rvFoods = findViewById(R.id.rvFoods);
        progressBar = findViewById(R.id.progressBar);
        categoryAll = findViewById(R.id.categoryAll);
        categoryBurger = findViewById(R.id.categoryBurger);
        categoryPizza = findViewById(R.id.categoryPizza);
        categorySushi = findViewById(R.id.categorySushi);

        // Init API service
        apiService = ApiClient.getClient().create(ApiService.class);

        // Setup RecyclerView
        foodAdapter = new FoodAdapter(this, favoriteManager);
        rvFoods.setLayoutManager(new LinearLayoutManager(this));
        rvFoods.setAdapter(foodAdapter);

        // Display user info
        String userName = sessionManager.getUserName();
        tvUserName.setText("Xin chào,\n" + userName);

        // Bottom navigation
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_favorites) {
                startActivity(new Intent(HomeActivity.this, FavoritesActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_orders) {
                startActivity(new Intent(HomeActivity.this, OrdersActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_account) {
                startActivity(new Intent(HomeActivity.this, AccountActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });

        // Load foods
        loadFoods(null);

        // Search functionality
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                foodAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Category filters
        categoryAll.setOnClickListener(v -> {
            selectCategory(null, categoryAll);
            loadFoods(null);
        });

        categoryBurger.setOnClickListener(v -> {
            selectCategory("burger", categoryBurger);
            // TODO: Get actual category ID from API
            loadFoods(null);
        });

        categoryPizza.setOnClickListener(v -> {
            selectCategory("pizza", categoryPizza);
            loadFoods(null);
        });

        categorySushi.setOnClickListener(v -> {
            selectCategory("sushi", categorySushi);
            loadFoods(null);
        });

        // Click listeners
        ivNotification.setOnClickListener(v -> {
            // TODO: Open notifications
        });

        ivCart.setOnClickListener(v -> {
            // TODO: Open cart
        });
    }

    private void selectCategory(String categoryId, LinearLayout selectedView) {
        this.selectedCategoryId = categoryId;
        
        // Reset all categories
        resetCategoryStyle(categoryAll);
        resetCategoryStyle(categoryBurger);
        resetCategoryStyle(categoryPizza);
        resetCategoryStyle(categorySushi);
        
        // Highlight selected
        highlightCategory(selectedView);
    }

    private void resetCategoryStyle(LinearLayout category) {
        ImageView icon = (ImageView) category.getChildAt(0);
        icon.setBackgroundResource(R.drawable.bg_category);
    }

    private void highlightCategory(LinearLayout category) {
        ImageView icon = (ImageView) category.getChildAt(0);
        icon.setBackgroundResource(R.drawable.bg_category_selected);
    }

    private void loadFoods(String categoryId) {
        progressBar.setVisibility(View.VISIBLE);
        rvFoods.setVisibility(View.GONE);

        Call<List<Food>> call = apiService.getFoods(categoryId, null);
        call.enqueue(new Callback<List<Food>>() {
            @Override
            public void onResponse(Call<List<Food>> call, Response<List<Food>> response) {
                progressBar.setVisibility(View.GONE);
                rvFoods.setVisibility(View.VISIBLE);

                if (response.isSuccessful() && response.body() != null) {
                    allFoods = response.body();
                    foodAdapter.setFoodList(allFoods);
                    tvFoodCount.setText(allFoods.size() + " món");
                } else {
                    Toast.makeText(HomeActivity.this, 
                            "Không thể tải danh sách món ăn", 
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Food>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                rvFoods.setVisibility(View.VISIBLE);
                Toast.makeText(HomeActivity.this, 
                        "Lỗi kết nối: " + t.getMessage(), 
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onFoodClick(Food food) {
        // TODO: Navigate to food detail
        Toast.makeText(this, "Clicked: " + food.getName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onFavoriteClick(Food food) {
        boolean isFavorite = favoriteManager.isFavorite(food.get_id());
        if (isFavorite) {
            Toast.makeText(this, "Đã thêm " + food.getName() + " vào yêu thích", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Đã xóa " + food.getName() + " khỏi yêu thích", Toast.LENGTH_SHORT).show();
        }
    }
}

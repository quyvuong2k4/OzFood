package com.tuyenmoc2k4.oz_food;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.tuyenmoc2k4.oz_food.adapters.FoodAdapter;
import com.tuyenmoc2k4.oz_food.models.Food;
import com.tuyenmoc2k4.oz_food.utils.CartManager;
import com.tuyenmoc2k4.oz_food.utils.FavoriteManager;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity implements FoodAdapter.OnFoodClickListener {
    private BottomNavigationView bottomNav;
    private RecyclerView rvFavorites;
    private TextView tvEmptyMessage;
    private TextView tvFavHeaderCount;
    private TextView tvFavResultCount;
    private EditText etFavSearch;
    private ChipGroup cgFavCategory;
    private Chip chipFavAll, chipFavBurger, chipFavPizza, chipFavSushi;
    private FoodAdapter foodAdapter;
    private FavoriteManager favoriteManager;
    private CartManager cartManager;
    private List<Food> allFavorites = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);
        
        // Init FavoriteManager & CartManager
        favoriteManager = new FavoriteManager(this);
        cartManager = new CartManager(this);
        
        // Init views
        rvFavorites = findViewById(R.id.rvFavorites);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        tvFavHeaderCount = findViewById(R.id.tvFavHeaderCount);
        tvFavResultCount = findViewById(R.id.tvFavResultCount);
        etFavSearch = findViewById(R.id.etFavSearch);
        cgFavCategory = findViewById(R.id.cgFavCategory);
        chipFavAll = findViewById(R.id.chipFavAll);
        chipFavBurger = findViewById(R.id.chipFavBurger);
        chipFavPizza = findViewById(R.id.chipFavPizza);
        chipFavSushi = findViewById(R.id.chipFavSushi);

        ImageView ivBack = findViewById(R.id.ivBack);
        ivBack.setOnClickListener(v -> {
            startActivity(new Intent(FavoritesActivity.this, HomeActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });

        // Setup RecyclerView with 2-column grid
        foodAdapter = new FoodAdapter(this, favoriteManager);
        GridLayoutManager glm = new GridLayoutManager(this, 2);
        rvFavorites.setLayoutManager(glm);
        rvFavorites.setAdapter(foodAdapter);
        int space = dp(12);
        rvFavorites.addItemDecoration(new SpaceItemDecoration(space, space));

        // Search in favorites
        etFavSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFavoriteFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Category chips filter
        cgFavCategory.setOnCheckedChangeListener((group, checkedId) -> applyFavoriteFilters());
        cgFavCategory.check(chipFavAll.getId());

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
        allFavorites = favoriteManager.getFavorites();
        applyFavoriteFilters();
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

    @Override
    public void onAddToCart(Food food) {
        if (cartManager == null) {
            cartManager = new CartManager(this);
        }
        cartManager.addToCart(food);
        Toast.makeText(this, "Đã thêm " + food.getName() + " vào giỏ hàng", Toast.LENGTH_SHORT).show();
    }

    private void applyFavoriteFilters() {
        if (allFavorites == null) {
            allFavorites = new ArrayList<>();
        }

        String query = etFavSearch != null ? etFavSearch.getText().toString().trim().toLowerCase() : "";
        String categoryFilter = null;
        if (cgFavCategory != null) {
            int checkedId = cgFavCategory.getCheckedChipId();
            if (checkedId == chipFavBurger.getId()) {
                categoryFilter = "burger";
            } else if (checkedId == chipFavPizza.getId()) {
                categoryFilter = "pizza";
            } else if (checkedId == chipFavSushi.getId()) {
                categoryFilter = "sushi";
            }
        }

        List<Food> filtered = new ArrayList<>();
        for (Food food : allFavorites) {
            if (food.getName() == null) continue;
            String nameLower = food.getName().toLowerCase();

            if (!query.isEmpty() && !nameLower.contains(query)) {
                continue;
            }

            if (categoryFilter != null && !nameLower.contains(categoryFilter)) {
                continue;
            }

            filtered.add(food);
        }

        foodAdapter.setFoodList(filtered);

        boolean showEmpty = allFavorites.isEmpty() || filtered.isEmpty();
        rvFavorites.setVisibility(showEmpty ? android.view.View.GONE : android.view.View.VISIBLE);
        tvEmptyMessage.setVisibility(showEmpty ? android.view.View.VISIBLE : android.view.View.GONE);

        if (tvFavHeaderCount != null) {
            tvFavHeaderCount.setText(allFavorites.size() + " món ăn yêu thích");
        }
        if (tvFavResultCount != null) {
            tvFavResultCount.setText(filtered.size() + " món");
        }

        updateFavoriteBadge();
    }

    private void updateFavoriteBadge() {
        if (bottomNav == null) return;
        int count = favoriteManager.getFavoriteCount();
        BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_favorites);
        if (count > 0) {
            badge.setVisible(true);
            badge.setNumber(count);
        } else {
            badge.clearNumber();
            badge.setVisible(false);
        }
    }

    private int dp(int v) { return Math.round(getResources().getDisplayMetrics().density * v); }

    private static class SpaceItemDecoration extends RecyclerView.ItemDecoration {
        private final int spaceH;
        private final int spaceV;
        SpaceItemDecoration(int spaceH, int spaceV) {
            this.spaceH = spaceH; this.spaceV = spaceV;
        }
        @Override
        public void getItemOffsets(android.graphics.Rect outRect, android.view.View view, RecyclerView parent, RecyclerView.State state) {
            int pos = parent.getChildAdapterPosition(view);
            outRect.top = spaceV / 2;
            outRect.bottom = spaceV / 2;
            // Left/Right spacing for two columns
            if (pos % 2 == 0) { // left column
                outRect.left = spaceH;
                outRect.right = spaceH / 2;
            } else { // right column
                outRect.left = spaceH / 2;
                outRect.right = spaceH;
            }
        }
    }
}

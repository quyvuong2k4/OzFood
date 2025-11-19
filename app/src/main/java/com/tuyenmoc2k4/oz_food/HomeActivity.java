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
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.RangeSlider;
import com.bumptech.glide.Glide;
import com.tuyenmoc2k4.oz_food.adapters.FoodAdapter;
import com.tuyenmoc2k4.oz_food.adapters.CartAdapter;
import com.tuyenmoc2k4.oz_food.models.Food;
import com.tuyenmoc2k4.oz_food.models.CartItem;
import com.tuyenmoc2k4.oz_food.utils.CartManager;
import com.tuyenmoc2k4.oz_food.utils.FavoriteManager;
import com.tuyenmoc2k4.oz_food.utils.SessionManager;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.Manifest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity implements FoodAdapter.OnFoodClickListener {
    private SessionManager sessionManager;
    private FavoriteManager favoriteManager;
    private CartManager cartManager;
    private ApiService apiService;
    private TextView tvUserName, tvLocation, tvFoodCount, tvCartBadge;
    private EditText etSearch;
    private ImageView ivNotification, ivCart, ivAvatar, ivFilter;
    private BottomNavigationView bottomNav;
    private RecyclerView rvFoods;
    private ProgressBar progressBar;
    private FoodAdapter foodAdapter;
    private CartAdapter cartAdapter;
    private LinearLayout categoryAll, categoryBurger, categoryPizza, categorySushi;
    private String selectedCategoryId = null;
    private List<Food> allFoods = new ArrayList<>();
    private static final int REQ_LOCATION_HOME = 3011;
    private final ExecutorService bg = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Init SessionManager, FavoriteManager, CartManager
        sessionManager = new SessionManager(this);
        favoriteManager = new FavoriteManager(this);
        cartManager = new CartManager(this);

        // Check if user is logged in
        if (!sessionManager.isLoggedIn() && !sessionManager.isGuest()) {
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
        tvCartBadge = findViewById(R.id.tvCartBadge);
        ivAvatar = findViewById(R.id.ivAvatar);
        ivFilter = findViewById(R.id.ivFilter);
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
        String userName = sessionManager.isGuest() ? "Khách" : sessionManager.getUserName();
        if (userName == null || userName.trim().isEmpty()) userName = "Khách";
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

        // Update badges
        updateCartBadge();
        updateFavoriteBadge();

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

        ivCart.setOnClickListener(v -> openCartBottomSheet());

        ivFilter.setOnClickListener(v -> openFilterBottomSheet());

        // Click to locate address on Home
        tvLocation.setOnClickListener(v -> tryLocateAndSet());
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

    private void openFilterBottomSheet() {
        if (allFoods == null || allFoods.isEmpty()) {
            Toast.makeText(this, "Chưa có món để lọc", Toast.LENGTH_SHORT).show();
            return;
        }

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_filter, null);
        dialog.setContentView(view);

        // Views
        TextView tvResetFilter = view.findViewById(R.id.tvResetFilter);
        RangeSlider priceRangeSlider = view.findViewById(R.id.priceRangeSlider);
        TextView tvPriceRange = view.findViewById(R.id.tvPriceRange);
        ChipGroup cgRating = view.findViewById(R.id.cgRating);
        Chip chipRatingAll = view.findViewById(R.id.chipRatingAll);
        Chip chipRating3 = view.findViewById(R.id.chipRating3);
        Chip chipRating4 = view.findViewById(R.id.chipRating4);
        Chip chipRating45 = view.findViewById(R.id.chipRating45);
        MaterialButton btnApplyFilter = view.findViewById(R.id.btnApplyFilter);

        // Sort radio group
        android.widget.RadioGroup rgSort = view.findViewById(R.id.rgSort);
        android.widget.RadioButton rbSortPopular = view.findViewById(R.id.rbSortPopular);
        android.widget.RadioButton rbSortPriceLowHigh = view.findViewById(R.id.rbSortPriceLowHigh);
        android.widget.RadioButton rbSortPriceHighLow = view.findViewById(R.id.rbSortPriceHighLow);
        android.widget.RadioButton rbSortDiscountHigh = view.findViewById(R.id.rbSortDiscountHigh);

        // Default selections
        rbSortPopular.setChecked(true);
        chipRatingAll.setChecked(true);

        // Set initial price range values
        priceRangeSlider.setValues(0f, 500000f);

        // Price range listener
        priceRangeSlider.addOnChangeListener((slider, value, fromUser) -> {
            float min = slider.getValues().get(0);
            float max = slider.getValues().get(1);
            tvPriceRange.setText(formatPrice(min) + " - " + formatPrice(max));
        });

        tvResetFilter.setOnClickListener(v -> {
            rbSortPopular.setChecked(true);
            priceRangeSlider.setValues(0f, 500000f);
            tvPriceRange.setText("0đ - 500.000đ");
            cgRating.check(chipRatingAll.getId());
        });

        btnApplyFilter.setOnClickListener(v -> {
            float minPrice = priceRangeSlider.getValues().get(0);
            float maxPrice = priceRangeSlider.getValues().get(1);

            int checkedChipId = cgRating.getCheckedChipId();
            float minRating;
            if (checkedChipId == chipRating3.getId()) {
                minRating = 3f;
            } else if (checkedChipId == chipRating4.getId()) {
                minRating = 4f;
            } else if (checkedChipId == chipRating45.getId()) {
                minRating = 4.5f;
            } else {
                minRating = 0f; // Tất cả
            }

            java.util.List<Food> filtered = new java.util.ArrayList<>();
            for (Food food : allFoods) {
                double price = food.getPrice();
                // Hiện tại rating cố định 4.5
                float rating = 4.5f;

                if (price >= minPrice && price <= maxPrice && rating >= minRating) {
                    filtered.add(food);
                }
            }

            // Sort
            if (rbSortPriceLowHigh.isChecked()) {
                java.util.Collections.sort(filtered, (a, b) -> Double.compare(a.getPrice(), b.getPrice()));
            } else if (rbSortPriceHighLow.isChecked()) {
                java.util.Collections.sort(filtered, (a, b) -> Double.compare(b.getPrice(), a.getPrice()));
            } else if (rbSortDiscountHigh.isChecked()) {
                java.util.Collections.sort(filtered, (a, b) -> Integer.compare(b.getDiscount(), a.getDiscount()));
            } else {
                // Phổ biến nhất: tạm thời sort theo price giảm dần như mock
                java.util.Collections.sort(filtered, (a, b) -> Double.compare(b.getPrice(), a.getPrice()));
            }

            foodAdapter.setFoodList(filtered);
            tvFoodCount.setText(filtered.size() + " món");

            dialog.dismiss();
        });

        dialog.show();
    }

    private void openFoodDetailBottomSheet(Food food) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_food_detail, null);
        dialog.setContentView(view);

        ImageView ivFoodImage = view.findViewById(R.id.ivFoodImage);
        TextView tvName = view.findViewById(R.id.tvName);
        TextView tvMeta = view.findViewById(R.id.tvMeta);
        TextView tvRestaurant = view.findViewById(R.id.tvRestaurant);
        TextView tvDescription = view.findViewById(R.id.tvDescription);
        TextView tvBadge = view.findViewById(R.id.tvBadge);
        TextView tvRating = view.findViewById(R.id.tvRating);
        TextView tvQuantity = view.findViewById(R.id.tvQuantity);
        MaterialButton btnMinus = view.findViewById(R.id.btnMinus);
        MaterialButton btnPlus = view.findViewById(R.id.btnPlus);
        MaterialButton btnAddToCart = view.findViewById(R.id.btnAddToCart);
        ImageView ivFavoriteSheet = view.findViewById(R.id.ivFavoriteSheet);

        if (food.getImage() != null && !food.getImage().isEmpty()) {
            Glide.with(this)
                    .load(food.getImage())
                    .placeholder(R.drawable.food_placeholder)
                    .error(R.drawable.food_placeholder)
                    .centerCrop()
                    .into(ivFoodImage);
        } else {
            ivFoodImage.setImageResource(R.drawable.food_placeholder);
        }

        tvName.setText(food.getName());
        tvMeta.setText("25-30 phút  •  2.5 km");
        // Badge “Bán chạy” theo discount
        if (food.getDiscount() > 15) {
            tvBadge.setVisibility(View.VISIBLE);
            tvBadge.setText("Bán chạy");
        } else if (food.getDiscount() > 0) {
            tvBadge.setVisibility(View.VISIBLE);
            tvBadge.setText("Ưu đãi");
        } else {
            tvBadge.setVisibility(View.GONE);
        }
        // Rating mock
        tvRating.setText("4.8");
        if (food.getRestaurantId() != null && food.getRestaurantId().getName() != null) {
            tvRestaurant.setText("Nhà hàng: " + food.getRestaurantId().getName());
        } else {
            tvRestaurant.setVisibility(View.GONE);
        }
        if (food.getDescription() != null && !food.getDescription().isEmpty()) {
            tvDescription.setText(food.getDescription());
        } else {
            tvDescription.setVisibility(View.GONE);
        }

        // Initialize favorite icon state
        final boolean[] isFav = { favoriteManager.isFavorite(food.get_id()) };
        if (isFav[0]) {
            ivFavoriteSheet.setBackgroundResource(R.drawable.bg_oval_red);
            ivFavoriteSheet.setImageResource(R.drawable.ic_favorite_filled_white);
        } else {
            ivFavoriteSheet.setBackgroundResource(R.drawable.bg_oval_white);
            ivFavoriteSheet.setImageResource(R.drawable.ic_favorite_outline);
        }
        ivFavoriteSheet.setOnClickListener(v -> {
            boolean nowFav = favoriteManager.toggleFavorite(food);
            isFav[0] = nowFav;
            if (nowFav) {
                ivFavoriteSheet.setBackgroundResource(R.drawable.bg_oval_red);
                ivFavoriteSheet.setImageResource(R.drawable.ic_favorite_filled_white);
                Toast.makeText(this, "Đã thêm " + food.getName() + " vào yêu thích", Toast.LENGTH_SHORT).show();
            } else {
                ivFavoriteSheet.setBackgroundResource(R.drawable.bg_oval_white);
                ivFavoriteSheet.setImageResource(R.drawable.ic_favorite_outline);
                Toast.makeText(this, "Đã xóa " + food.getName() + " khỏi yêu thích", Toast.LENGTH_SHORT).show();
            }
            updateFavoriteBadge();
        });

        final int[] qty = {1};
        tvQuantity.setText(String.valueOf(qty[0]));
        btnAddToCart.setText("Thêm vào giỏ - " + formatPrice((float) (food.getPrice() * qty[0])));

        btnMinus.setOnClickListener(v -> {
            if (qty[0] > 1) {
                qty[0]--;
                tvQuantity.setText(String.valueOf(qty[0]));
                btnAddToCart.setText("Thêm vào giỏ - " + formatPrice((float) (food.getPrice() * qty[0])));
            }
        });
        btnPlus.setOnClickListener(v -> {
            qty[0]++;
            tvQuantity.setText(String.valueOf(qty[0]));
            btnAddToCart.setText("Thêm vào giỏ - " + formatPrice((float) (food.getPrice() * qty[0])));
        });
        btnAddToCart.setOnClickListener(v -> {
            cartManager.addToCart(food, qty[0]);
            updateCartBadge();
            Toast.makeText(this, "Đã thêm " + qty[0] + " x " + food.getName() + " vào giỏ hàng", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    private String formatPrice(float price) {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        formatter.setMaximumFractionDigits(0);
        formatter.setGroupingUsed(true);
        return formatter.format(price) + "đ";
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
        openFoodDetailBottomSheet(food);
    }

    @Override
    public void onFavoriteClick(Food food) {
        boolean isFavorite = favoriteManager.isFavorite(food.get_id());
        if (isFavorite) {
            Toast.makeText(this, "Đã thêm " + food.getName() + " vào yêu thích", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Đã xóa " + food.getName() + " khỏi yêu thích", Toast.LENGTH_SHORT).show();
        }
        updateFavoriteBadge();
    }

    @Override
    public void onAddToCart(Food food) {
        cartManager.addToCart(food);
        updateCartBadge();
        Toast.makeText(this, "Đã thêm " + food.getName() + " vào giỏ hàng", Toast.LENGTH_SHORT).show();
    }

    private void updateCartBadge() {
        int count = cartManager.getTotalQuantity();
        if (count > 0) {
            tvCartBadge.setVisibility(View.VISIBLE);
            if (count > 99) {
                tvCartBadge.setText("99+");
            } else {
                tvCartBadge.setText(String.valueOf(count));
            }
        } else {
            tvCartBadge.setVisibility(View.GONE);
        }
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

    private void openCartBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_cart, null);
        dialog.setContentView(view);

        RecyclerView rvCartItems = view.findViewById(R.id.rvCartItems);
        TextView tvEmptyCart = view.findViewById(R.id.tvEmptyCart);
        TextView tvSubtotal = view.findViewById(R.id.tvSubtotal);
        TextView tvDeliveryFee = view.findViewById(R.id.tvDeliveryFee);
        TextView tvTotal = view.findViewById(R.id.tvTotal);
        TextView tvCloseCart = view.findViewById(R.id.tvCloseCart);
        MaterialButton btnCheckout = view.findViewById(R.id.btnCheckout);

        cartAdapter = new CartAdapter(new CartAdapter.OnCartItemChangeListener() {
            @Override
            public void onQuantityChanged(CartItem item, int newQuantity) {
                cartManager.updateQuantity(item.getFoodId(), newQuantity);
                bindCartData(cartAdapter, tvEmptyCart, tvSubtotal, tvDeliveryFee, tvTotal);
                updateCartBadge();
            }

            @Override
            public void onRemoveItem(CartItem item) {
                cartManager.removeItem(item.getFoodId());
                bindCartData(cartAdapter, tvEmptyCart, tvSubtotal, tvDeliveryFee, tvTotal);
                updateCartBadge();
            }
        });

        rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        rvCartItems.setAdapter(cartAdapter);

        bindCartData(cartAdapter, tvEmptyCart, tvSubtotal, tvDeliveryFee, tvTotal);

        tvCloseCart.setOnClickListener(v -> dialog.dismiss());

        btnCheckout.setOnClickListener(v -> {
            if (cartManager.getTotalQuantity() == 0) {
                Toast.makeText(this, "Giỏ hàng trống", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!sessionManager.isLoggedIn()) {
                new AlertDialog.Builder(this)
                        .setTitle("Cần đăng nhập")
                        .setMessage("Vui lòng đăng nhập hoặc đăng ký để tiếp tục đặt hàng.")
                        .setPositiveButton("Đăng nhập", (d, which) -> {
                            Intent i = new Intent(HomeActivity.this, LoginActivity.class);
                            startActivity(i);
                        })
                        .setNegativeButton("Đăng ký", (d, which) -> {
                            Intent i = new Intent(HomeActivity.this, RegisterActivity.class);
                            startActivity(i);
                        })
                        .setNeutralButton("Hủy", null)
                        .show();
                return;
            }

            // Logged in -> navigate to Checkout
            Intent toCheckout = new Intent(HomeActivity.this, CheckoutActivity.class);
            startActivity(toCheckout);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void bindCartData(CartAdapter cartAdapter, TextView tvEmptyCart,
                              TextView tvSubtotal, TextView tvDeliveryFee, TextView tvTotal) {
        List<CartItem> items = cartManager.getCartItems();
        cartAdapter.setItems(items);

        if (items.isEmpty()) {
            tvEmptyCart.setVisibility(View.VISIBLE);
        } else {
            tvEmptyCart.setVisibility(View.GONE);
        }

        double subtotal = cartManager.getSubtotal();
        double delivery = cartManager.getDeliveryFee();
        double total = cartManager.getTotal();

        tvSubtotal.setText(formatPrice((float) subtotal));
        tvDeliveryFee.setText(formatPrice((float) delivery));
        tvTotal.setText(formatPrice((float) total));
    }

    private void tryLocateAndSet() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != getPackageManager().PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION_HOME);
            return;
        }
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        Location loc = null;
        try { loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER); } catch (SecurityException ignored) {}
        if (loc == null) {
            try { loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER); } catch (SecurityException ignored) {}
        }
        if (loc == null) {
            Toast.makeText(this, "Không lấy được vị trí. Hãy bật GPS", Toast.LENGTH_SHORT).show();
            return;
        }
        final Location fLoc = loc;
        bg.execute(() -> {
            try {
                Geocoder geocoder = new Geocoder(HomeActivity.this, new Locale("vi", "VN"));
                List<Address> list = geocoder.getFromLocation(fLoc.getLatitude(), fLoc.getLongitude(), 1);
                if (list != null && !list.isEmpty()) {
                    String line = list.get(0).getAddressLine(0);
                    runOnUiThread(() -> tvLocation.setText(line));
                } else {
                    runOnUiThread(() -> Toast.makeText(HomeActivity.this, "Không tìm được địa chỉ", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(HomeActivity.this, "Lỗi định vị: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION_HOME) {
            if (grantResults.length > 0 && grantResults[0] == getPackageManager().PERMISSION_GRANTED) {
                tryLocateAndSet();
            } else {
                Toast.makeText(this, "Bạn đã từ chối quyền vị trí", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

package com.tuyenmoc2k4.oz_food;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.tuyenmoc2k4.oz_food.models.Food;
import com.tuyenmoc2k4.oz_food.utils.CartManager;

import java.text.NumberFormat;
import java.util.Locale;

public class FoodDetailActivity extends AppCompatActivity {
    private ImageButton btnBack;
    private ImageView ivFoodImage;
    private TextView tvBadge, tvRating, tvName, tvMeta, tvRestaurant, tvDescription, tvQuantity;
    private MaterialButton btnMinus, btnPlus, btnAddToCart;
    private int quantity = 1;
    private Food food;
    private CartManager cartManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_detail);

        btnBack = findViewById(R.id.btnBack);
        ivFoodImage = findViewById(R.id.ivFoodImage);
        tvBadge = findViewById(R.id.tvBadge);
        tvRating = findViewById(R.id.tvRating);
        tvName = findViewById(R.id.tvName);
        tvMeta = findViewById(R.id.tvMeta);
        tvRestaurant = findViewById(R.id.tvRestaurant);
        tvDescription = findViewById(R.id.tvDescription);
        tvQuantity = findViewById(R.id.tvQuantity);
        btnMinus = findViewById(R.id.btnMinus);
        btnPlus = findViewById(R.id.btnPlus);
        btnAddToCart = findViewById(R.id.btnAddToCart);

        cartManager = new CartManager(this);

        String json = getIntent().getStringExtra("food_json");
        if (json == null) {
            Toast.makeText(this, "Không có dữ liệu món ăn", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        food = new Gson().fromJson(json, Food.class);

        bindFood();

        btnBack.setOnClickListener(v -> finish());
        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                updateQuantityUi();
            }
        });
        btnPlus.setOnClickListener(v -> {
            quantity++;
            updateQuantityUi();
        });
        btnAddToCart.setOnClickListener(v -> {
            cartManager.addToCart(food, quantity);
            Toast.makeText(this, "Đã thêm " + quantity + " x " + food.getName() + " vào giỏ hàng", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void bindFood() {
        tvName.setText(food.getName());
        String meta = "25-30 phút  •  2.5 km"; // mock meta similar to UI
        tvMeta.setText(meta);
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
        // Badge & Rating (mock)
        if (food.getDiscount() > 15) {
            tvBadge.setVisibility(View.VISIBLE);
            tvBadge.setText("Bán chạy");
        } else {
            tvBadge.setVisibility(View.GONE);
        }
        tvRating.setText("4.9");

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

        updateQuantityUi();
    }

    private void updateQuantityUi() {
        tvQuantity.setText(String.valueOf(quantity));
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        formatter.setMaximumFractionDigits(0);
        formatter.setGroupingUsed(true);
        String priceText = formatter.format(food.getPrice() * quantity) + "đ";
        btnAddToCart.setText("Thêm vào giỏ - " + priceText);
    }
}

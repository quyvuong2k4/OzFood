package com.tuyenmoc2k4.oz_food.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.tuyenmoc2k4.oz_food.R;
import com.tuyenmoc2k4.oz_food.models.Food;
import com.tuyenmoc2k4.oz_food.utils.FavoriteManager;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {
    private List<Food> foodList;
    private List<Food> foodListFull; // For search
    private OnFoodClickListener listener;
    private FavoriteManager favoriteManager;

    public interface OnFoodClickListener {
        void onFoodClick(Food food);
        void onFavoriteClick(Food food);
        void onAddToCart(Food food);
    }

    public FoodAdapter(OnFoodClickListener listener, FavoriteManager favoriteManager) {
        this.foodList = new ArrayList<>();
        this.foodListFull = new ArrayList<>();
        this.listener = listener;
        this.favoriteManager = favoriteManager;
    }

    public void setFoodList(List<Food> foodList) {
        this.foodList = foodList;
        this.foodListFull = new ArrayList<>(foodList);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        foodList.clear();
        if (query.isEmpty()) {
            foodList.addAll(foodListFull);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            for (Food food : foodListFull) {
                if (food.getName().toLowerCase().contains(lowerCaseQuery) ||
                    (food.getDescription() != null && food.getDescription().toLowerCase().contains(lowerCaseQuery))) {
                    foodList.add(food);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        Food food = foodList.get(position);
        holder.bind(food);
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    class FoodViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivFoodImage, ivFavorite;
        private TextView tvFoodName, tvFoodDescription, tvFoodPrice, tvDeliveryTime, tvDiscount, tvRating;
        private View badgeBestSeller, btnAddToCart;

        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFoodImage = itemView.findViewById(R.id.ivFoodImage);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
            tvFoodName = itemView.findViewById(R.id.tvFoodName);
            tvFoodDescription = itemView.findViewById(R.id.tvFoodDescription);
            tvFoodPrice = itemView.findViewById(R.id.tvFoodPrice);
            tvDeliveryTime = itemView.findViewById(R.id.tvDeliveryTime);
            tvDiscount = itemView.findViewById(R.id.tvDiscount);
            tvRating = itemView.findViewById(R.id.tvRating);
            badgeBestSeller = itemView.findViewById(R.id.badgeBestSeller);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }

        public void bind(Food food) {
            tvFoodName.setText(food.getName());
            
            // Description
            if (food.getDescription() != null && !food.getDescription().isEmpty()) {
                tvFoodDescription.setText(food.getDescription());
                tvFoodDescription.setVisibility(View.VISIBLE);
            } else {
                tvFoodDescription.setVisibility(View.GONE);
            }
            
            // Format price with thousand separators
            NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
            formatter.setMaximumFractionDigits(0);
            formatter.setGroupingUsed(true);
            String priceText = formatter.format(food.getPrice()) + "đ";
            tvFoodPrice.setText(priceText);

            // Delivery time (mock data: 15-30 phút based on price range)
            int deliveryMin = (int) (15 + (food.getPrice() / 10000));
            int deliveryMax = deliveryMin + 10;
            tvDeliveryTime.setText(deliveryMin + "-" + deliveryMax + " phút");

            // Discount
            if (food.getDiscount() > 0) {
                tvDiscount.setVisibility(View.VISIBLE);
                tvDiscount.setText("-" + food.getDiscount() + "%");
            } else {
                tvDiscount.setVisibility(View.GONE);
            }

            // Rating (mock data for now)
            tvRating.setText("4.5");

            // Badge logic based on price/discount
            TextView badgeText = (TextView) badgeBestSeller;
            if (food.getDiscount() > 15) {
                badgeText.setText("Bán chạy");
                badgeText.setBackgroundResource(R.drawable.bg_badge_orange);
                badgeText.setVisibility(View.VISIBLE);
            } else if (food.getDiscount() > 0 && food.getDiscount() <= 15) {
                badgeText.setText("Mới");
                badgeText.setBackgroundResource(R.drawable.bg_badge_green);
                badgeText.setVisibility(View.VISIBLE);
            } else if (food.getPrice() > 100000) {
                badgeText.setText("Phổ biến");
                badgeText.setBackgroundResource(R.drawable.bg_badge_orange);
                badgeText.setVisibility(View.VISIBLE);
            } else {
                badgeText.setVisibility(View.GONE);
            }

            // Load image with Glide
            if (food.getImage() != null && !food.getImage().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(food.getImage())
                        .placeholder(R.drawable.food_placeholder)
                        .error(R.drawable.food_placeholder)
                        .centerCrop()
                        .into(ivFoodImage);
            } else {
                ivFoodImage.setImageResource(R.drawable.food_placeholder);
            }

            // Update favorite icon based on status
            updateFavoriteIcon(food);

            // Click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFoodClick(food);
                }
            });

            ivFavorite.setOnClickListener(v -> {
                // Toggle favorite
                boolean isFavorite = favoriteManager.toggleFavorite(food);

                // Update icon + background immediately
                if (isFavorite) {
                    ivFavorite.setBackgroundResource(R.drawable.bg_oval_red);
                    ivFavorite.setImageResource(R.drawable.ic_favorite_filled_white);
                } else {
                    ivFavorite.setBackgroundResource(R.drawable.bg_oval_white);
                    ivFavorite.setImageResource(R.drawable.ic_favorite_outline);
                }

                // Notify listener
                if (listener != null) {
                    listener.onFavoriteClick(food);
                }
            });

            btnAddToCart.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddToCart(food);
                }
            });
        }
        
        private void updateFavoriteIcon(Food food) {
            if (favoriteManager.isFavorite(food.get_id())) {
                ivFavorite.setBackgroundResource(R.drawable.bg_oval_red);
                ivFavorite.setImageResource(R.drawable.ic_favorite_filled_white);
            } else {
                ivFavorite.setBackgroundResource(R.drawable.bg_oval_white);
                ivFavorite.setImageResource(R.drawable.ic_favorite_outline);
            }
        }
    }
}

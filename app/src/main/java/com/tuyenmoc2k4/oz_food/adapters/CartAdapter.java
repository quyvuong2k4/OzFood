package com.tuyenmoc2k4.oz_food.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.google.android.material.button.MaterialButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.tuyenmoc2k4.oz_food.R;
import com.tuyenmoc2k4.oz_food.models.CartItem;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    public interface OnCartItemChangeListener {
        void onQuantityChanged(CartItem item, int newQuantity);
        void onRemoveItem(CartItem item);
    }

    private List<CartItem> cartItems;
    private final OnCartItemChangeListener listener;

    public CartAdapter(OnCartItemChangeListener listener) {
        this.cartItems = new ArrayList<>();
        this.listener = listener;
    }

    public void setItems(List<CartItem> items) {
        this.cartItems = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivCartImage;
        private final TextView tvCartName;
        private final TextView tvCartPrice;
        private final TextView tvQuantity;
        private final MaterialButton btnMinus;
        private final MaterialButton btnPlus;
        private final MaterialButton btnRemove;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCartImage = itemView.findViewById(R.id.ivCartImage);
            tvCartName = itemView.findViewById(R.id.tvCartName);
            tvCartPrice = itemView.findViewById(R.id.tvCartPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }

        void bind(CartItem item) {
            tvCartName.setText(item.getName());
            NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
            formatter.setMaximumFractionDigits(0);
            formatter.setGroupingUsed(true);
            String priceText = formatter.format(item.getPrice()) + "đ";
            tvCartPrice.setText(priceText);
            int qty = item.getQuantity();
            tvQuantity.setText(String.valueOf(qty));
            if (qty >= 5) {
                tvQuantity.setTypeface(tvQuantity.getTypeface(), android.graphics.Typeface.BOLD);
                tvQuantity.setBackgroundResource(R.drawable.bg_qty_badge);
                tvQuantity.setPadding(10, 4, 10, 4);
            } else {
                tvQuantity.setTypeface(null, android.graphics.Typeface.NORMAL);
                tvQuantity.setBackground(null);
            }

            if (item.getImage() != null && !item.getImage().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(item.getImage())
                        .placeholder(R.drawable.food_placeholder)
                        .error(R.drawable.food_placeholder)
                        .centerCrop()
                        .into(ivCartImage);
            } else {
                ivCartImage.setImageResource(R.drawable.food_placeholder);
            }

            btnMinus.setOnClickListener(v -> {
                int current = item.getQuantity();
                int newQty = current - 1;
                if (listener != null) {
                    listener.onQuantityChanged(item, newQty);
                }
            });

            btnPlus.setOnClickListener(v -> {
                int current = item.getQuantity();
                int newQty = current + 1;
                if (listener != null) {
                    listener.onQuantityChanged(item, newQty);
                }
            });

            btnRemove.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRemoveItem(item);
                }
            });
        }
    }
}

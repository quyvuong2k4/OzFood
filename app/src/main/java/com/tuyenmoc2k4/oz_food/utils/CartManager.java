package com.tuyenmoc2k4.oz_food.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tuyenmoc2k4.oz_food.models.CartItem;
import com.tuyenmoc2k4.oz_food.models.Food;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static final String PREF_NAME = "CartPrefs";
    private static final String KEY_CART_ITEMS = "cart_items";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    private final Gson gson;

    public CartManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
        gson = new Gson();
    }

    public List<CartItem> getCartItems() {
        String json = pref.getString(KEY_CART_ITEMS, null);
        if (json != null) {
            Type type = new TypeToken<List<CartItem>>(){}.getType();
            return gson.fromJson(json, type);
        }
        return new ArrayList<>();
    }

    private void saveCartItems(List<CartItem> items) {
        String json = gson.toJson(items);
        editor.putString(KEY_CART_ITEMS, json);
        editor.apply();
    }

    public void addToCart(Food food) {
        addToCart(food, 1);
    }

    public void addToCart(Food food, int quantity) {
        if (quantity <= 0) return;
        List<CartItem> items = getCartItems();
        String foodId = food.get_id();

        for (CartItem item : items) {
            if (item.getFoodId().equals(foodId)) {
                item.setQuantity(item.getQuantity() + quantity);
                saveCartItems(items);
                return;
            }
        }

        CartItem newItem = new CartItem(
                foodId,
                food.getName(),
                food.getImage(),
                food.getPrice(),
                quantity,
                food.getDiscount()
        );
        items.add(newItem);
        saveCartItems(items);
    }

    public void updateQuantity(String foodId, int quantity) {
        List<CartItem> items = getCartItems();
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            if (item.getFoodId().equals(foodId)) {
                if (quantity <= 0) {
                    items.remove(i);
                } else {
                    item.setQuantity(quantity);
                }
                break;
            }
        }
        saveCartItems(items);
    }

    public void removeItem(String foodId) {
        List<CartItem> items = getCartItems();
        items.removeIf(item -> item.getFoodId().equals(foodId));
        saveCartItems(items);
    }

    public void clearCart() {
        editor.remove(KEY_CART_ITEMS);
        editor.apply();
    }

    public int getTotalQuantity() {
        int total = 0;
        for (CartItem item : getCartItems()) {
            total += item.getQuantity();
        }
        return total;
    }

    public double getSubtotal() {
        double sum = 0;
        for (CartItem item : getCartItems()) {
            sum += item.getTotalPrice();
        }
        return sum;
    }

    public double getDeliveryFee() {
        // Simple fixed fee for now
        if (getTotalQuantity() == 0) return 0;
        return 15000; // 15k
    }

    public double getTotal() {
        return getSubtotal() + getDeliveryFee();
    }
}

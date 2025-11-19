package com.tuyenmoc2k4.oz_food.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tuyenmoc2k4.oz_food.models.Order;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrderManager {
    private static final String PREF_NAME = "OrderPrefs";
    private static final String KEY_ORDERS = "orders";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    private final Gson gson;

    public OrderManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
        gson = new Gson();
    }

    public List<Order> getAll() {
        String json = pref.getString(KEY_ORDERS, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<Order>>(){}.getType();
        List<Order> list = gson.fromJson(json, type);
        if (list == null) list = new ArrayList<>();
        // sort by createdAt desc
        Collections.sort(list, (a,b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
        return list;
    }

    private void save(List<Order> orders) {
        editor.putString(KEY_ORDERS, gson.toJson(orders));
        editor.apply();
    }

    public void saveAll(List<Order> orders) {
        save(orders);
    }

    public void add(Order order) {
        List<Order> orders = getAll();
        orders.add(0, order);
        save(orders);
    }

    public void clear() {
        editor.remove(KEY_ORDERS).apply();
    }

    public List<Order> getByStatus(Order.Status status) {
        List<Order> result = new ArrayList<>();
        for (Order o : getAll()) {
            if (o.getStatus() == status) result.add(o);
        }
        return result;
    }

    // Remove local orders that are not synced to server (no serverId)
    public void purgeUnsynced() {
        List<Order> keep = new ArrayList<>();
        for (Order o : getAll()) {
            if (o.getServerId() != null && !o.getServerId().isEmpty()) keep.add(o);
        }
        save(keep);
    }
}

package com.tuyenmoc2k4.oz_food;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import com.tuyenmoc2k4.oz_food.adapters.OrdersAdapter;
import com.tuyenmoc2k4.oz_food.models.Order;
import com.tuyenmoc2k4.oz_food.utils.OrderManager;
import com.tuyenmoc2k4.oz_food.utils.SessionManager;

import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrdersActivity extends AppCompatActivity {
    private BottomNavigationView bottomNav;
    private TabLayout tabOrders;
    private androidx.recyclerview.widget.RecyclerView rvOrders;
    private OrdersAdapter adapter;
    private OrderManager orderManager;
    private SessionManager sessionManager;
    private ApiService apiService;
    private final List<Order> merged = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_orders);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_orders) {
                return true;
            } else if (itemId == R.id.nav_account) {
                startActivity(new Intent(this, AccountActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });

        // Orders list & tabs
        tabOrders = findViewById(R.id.tabOrders);
        rvOrders = findViewById(R.id.rvOrders);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrdersAdapter(order -> openOrderDetail(order));
        rvOrders.setAdapter(adapter);
        orderManager = new OrderManager(this);
        sessionManager = new SessionManager(this);
        apiService = ApiClient.getClient().create(ApiService.class);

        tabOrders.addTab(tabOrders.newTab().setText("Tất cả"));
        tabOrders.addTab(tabOrders.newTab().setText("Đang xử lý"));
        tabOrders.addTab(tabOrders.newTab().setText("Hoàn thành"));

        tabOrders.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { refresh(); }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) { refresh(); }
        });

        // Auto purge local unsynced orders as requested
        orderManager.purgeUnsynced();
        fetchAndMerge();
    }

    private void refresh() {
        int pos = tabOrders.getSelectedTabPosition();
        List<Order> filtered = new ArrayList<>();
        for (Order o : merged) {
            if (pos == 1 && o.getStatus() != Order.Status.PENDING) continue;
            if (pos == 2 && o.getStatus() != Order.Status.COMPLETED) continue;
            filtered.add(o);
        }
        adapter.setData(filtered);
    }

    private void fetchAndMerge() {
        merged.clear();
        // 1) server orders
        String bearer = sessionManager.getBearerToken();
        if (bearer != null) {
            apiService.getUserOrders(bearer).enqueue(new Callback<ResponseBody>() {
                @Override public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        try {
                            String json = response.body().string();
                            JSONArray arr = new JSONArray(json);
                            for (int i=0;i<arr.length();i++) {
                                JSONObject o = arr.getJSONObject(i);
                                merged.add(parseServerOrder(o));
                            }
                        } catch (Exception ignored) {}
                    }
                    // 2) local unsynced
                    merged.addAll(getLocalUnsynced());
                    refresh();
                }
                @Override public void onFailure(Call<ResponseBody> call, Throwable t) {
                    merged.addAll(getLocalUnsynced());
                    refresh();
                }
            });
        } else {
            // guest/no token -> only local
            merged.addAll(getLocalUnsynced());
            refresh();
        }
    }

    private List<Order> getLocalUnsynced() {
        List<Order> result = new ArrayList<>();
        for (Order o : orderManager.getAll()) {
            if (o.getServerId() == null || o.getServerId().isEmpty()) result.add(o);
        }
        return result;
    }

    private Order parseServerOrder(JSONObject obj) {
        Order od = new Order();
        try {
            od.setServerId(obj.optString("_id", null));
            od.setId("OZ" + obj.optString("_id", "").substring(Math.max(0, obj.optString("_id", "").length()-6)));
            // createdAt
            String created = obj.optString("createdAt", null);
            long ts = System.currentTimeMillis();
            if (created != null && !created.isEmpty()) {
                try {
                    java.text.SimpleDateFormat s1 = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US);
                    s1.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
                    ts = s1.parse(created).getTime();
                } catch (Exception e1) {
                    try {
                        java.text.SimpleDateFormat s2 = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US);
                        s2.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
                        ts = s2.parse(created).getTime();
                    } catch (Exception ignored) {}
                }
            }
            od.setCreatedAt(ts);
            // status
            String st = obj.optString("status", "pending");
            if ("pending".equals(st)) od.setStatus(Order.Status.PENDING);
            else if ("delivered".equals(st)) od.setStatus(Order.Status.COMPLETED);
            else od.setStatus(Order.Status.PENDING);
            // totals
            od.setTotal(obj.optDouble("totalPrice", 0));
            od.setSubtotal(od.getTotal());
            od.setDeliveryFee(0);
            od.setAddress(obj.optString("address", ""));
            od.setPhone(obj.optString("phone", ""));

            // items -> CartItem list
            JSONArray items = obj.optJSONArray("items");
            List<com.tuyenmoc2k4.oz_food.models.CartItem> list = new ArrayList<>();
            if (items != null) {
                for (int i=0;i<items.length();i++) {
                    JSONObject it = items.getJSONObject(i);
                    String foodId = it.optString("foodId");
                    int qty = it.optInt("quantity", 1);
                    double price = it.optDouble("price", 0);
                    String name = "Món";
                    String image = null;
                    Object foodField = it.opt("foodId");
                    if (foodField instanceof JSONObject) {
                        JSONObject f = (JSONObject) foodField;
                        foodId = f.optString("_id", foodId);
                        name = f.optString("name", name);
                        image = f.optString("image", null);
                    }
                    list.add(new com.tuyenmoc2k4.oz_food.models.CartItem(foodId, name, image, price, qty, 0));
                    if (i==0) od.setRestaurantName(name);
                }
            }
            od.setItems(list);
        } catch (Exception ignored) {}
        return od;
    }

    private void openOrderDetail(Order order) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_order_detail, null);
        dialog.setContentView(view);

        TextView tvOrderCode = view.findViewById(R.id.tvOrderCode);
        TextView tvOrderStatus = view.findViewById(R.id.tvOrderStatus);
        TextView tvOrderTime = view.findViewById(R.id.tvOrderTime);
        TextView tvAddress = view.findViewById(R.id.tvAddress);
        TextView tvPhone = view.findViewById(R.id.tvPhone);
        TextView tvNote = view.findViewById(R.id.tvNote);
        LinearLayout itemsContainer = view.findViewById(R.id.itemsContainer);
        TextView tvSubtotal = view.findViewById(R.id.tvSubtotal);
        TextView tvDeliveryFee = view.findViewById(R.id.tvDeliveryFee);
        TextView tvTotal = view.findViewById(R.id.tvTotal);
        MaterialButton btnResend = view.findViewById(R.id.btnResend);

        NumberFormat nf = NumberFormat.getInstance(new Locale("vi","VN"));
        nf.setMaximumFractionDigits(0);
        nf.setGroupingUsed(true);
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault());

        tvOrderCode.setText("#" + order.getId());
        tvOrderTime.setText(sdf.format(new Date(order.getCreatedAt())));
        if (order.getStatus() == Order.Status.PENDING) {
            tvOrderStatus.setText("Chờ xác nhận");
            tvOrderStatus.setBackgroundResource(R.drawable.bg_status_pending);
            tvOrderStatus.setTextColor(0xFF8C6200);
        } else if (order.getStatus() == Order.Status.COMPLETED) {
            tvOrderStatus.setText("Hoàn thành");
            tvOrderStatus.setBackgroundResource(R.drawable.bg_status_completed);
            tvOrderStatus.setTextColor(0xFF0B8A4E);
        } else {
            tvOrderStatus.setText("Đang xử lý");
            tvOrderStatus.setBackgroundResource(R.drawable.bg_status_shipping);
            tvOrderStatus.setTextColor(0xFF6A3CC3);
        }

        tvAddress.setText(order.getAddress() != null ? order.getAddress() : "");
        tvPhone.setText(order.getPhone() != null ? order.getPhone() : "");
        tvNote.setText("");

        itemsContainer.removeAllViews();
        if (order.getItems() != null) {
            for (com.tuyenmoc2k4.oz_food.models.CartItem it : order.getItems()) {
                View row = getLayoutInflater().inflate(R.layout.item_cart, itemsContainer, false);
                ImageView iv = row.findViewById(R.id.ivCartImage);
                TextView name = row.findViewById(R.id.tvCartName);
                TextView price = row.findViewById(R.id.tvCartPrice);
                TextView qty = row.findViewById(R.id.tvQuantity);
                View minus = row.findViewById(R.id.btnMinus);
                View plus = row.findViewById(R.id.btnPlus);
                View remove = row.findViewById(R.id.btnRemove);
                minus.setVisibility(View.GONE);
                plus.setVisibility(View.GONE);
                remove.setVisibility(View.GONE);

                name.setText(it.getName());
                price.setText(nf.format(it.getPrice()) + "đ");
                qty.setText(String.valueOf(it.getQuantity()));
                if (it.getImage() != null && !it.getImage().isEmpty()) {
                    com.bumptech.glide.Glide.with(this)
                            .load(it.getImage())
                            .placeholder(R.drawable.food_placeholder)
                            .error(R.drawable.food_placeholder)
                            .centerCrop()
                            .into(iv);
                } else {
                    iv.setImageResource(R.drawable.food_placeholder);
                }
                itemsContainer.addView(row);
            }
        }

        tvSubtotal.setText(nf.format(order.getSubtotal()) + "đ");
        tvDeliveryFee.setText(nf.format(order.getDeliveryFee()) + "đ");
        tvTotal.setText(nf.format(order.getTotal()) + "đ");

        if (order.getServerId() == null || order.getServerId().isEmpty()) {
            btnResend.setVisibility(View.VISIBLE);
            btnResend.setOnClickListener(v -> resendOrder(order, dialog));
        } else {
            btnResend.setVisibility(View.GONE);
        }

        dialog.show();
    }

    private void resendOrder(Order order, BottomSheetDialog dialog) {
        String bearer = sessionManager.getBearerToken();
        if (bearer == null) {
            Toast.makeText(this, "Cần đăng nhập để gửi lại đơn", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                // clear server cart
                retrofit2.Response<okhttp3.ResponseBody> clear = apiService.clearCart(bearer).execute();
                // add items
                for (com.tuyenmoc2k4.oz_food.models.CartItem it : order.getItems()) {
                    java.util.Map<String,Object> add = new java.util.HashMap<>();
                    add.put("foodId", it.getFoodId());
                    add.put("quantity", it.getQuantity());
                    retrofit2.Response<okhttp3.ResponseBody> addRes = apiService.addToCart(bearer, add).execute();
                    if (!addRes.isSuccessful()) {
                        String msg = null; try { if (addRes.errorBody()!=null) msg = addRes.errorBody().string(); } catch (Exception ignored) {}
                        String finalMsg = msg;
                        runOnUiThread(() -> Toast.makeText(this, "Thêm vào giỏ thất bại: " + addRes.code() + (finalMsg!=null?"\n"+finalMsg:""), Toast.LENGTH_LONG).show());
                        return;
                    }
                }
                // create order
                java.util.Map<String,Object> body = new java.util.HashMap<>();
                body.put("paymentMethod", "cod");
                body.put("address", order.getAddress() != null ? order.getAddress() : "");
                body.put("phone", order.getPhone() != null ? order.getPhone() : "");
                Response<ResponseBody> res = apiService.createOrder(bearer, body).execute();
                if (res.isSuccessful()) {
                    String resp = res.body()!=null?res.body().string():null;
                    String sid = null;
                    try {
                        if (resp!=null){
                            JSONObject obj = new JSONObject(resp);
                            if (obj.has("order")) sid = obj.getJSONObject("order").optString("_id", null);
                        }
                    } catch(Exception ignored){}
                    String finalSid = sid;
                    runOnUiThread(() -> {
                        if (finalSid != null) {
                            order.setServerId(finalSid);
                            Toast.makeText(this, "Đã gửi lại đơn lên server", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                            fetchAndMerge();
                        } else {
                            Toast.makeText(this, "Gửi lại thành công nhưng không nhận được ID", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    String serverMsg = null; try { if (res.errorBody()!=null) serverMsg = res.errorBody().string(); } catch (Exception ignored) {}
                    String finalMsg = serverMsg;
                    runOnUiThread(() -> Toast.makeText(this, "Gửi lại thất bại: " + res.code() + (finalMsg!=null?"\n"+finalMsg:""), Toast.LENGTH_LONG).show());
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Lỗi mạng: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}

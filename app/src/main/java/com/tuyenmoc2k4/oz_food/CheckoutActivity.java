package com.tuyenmoc2k4.oz_food;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.tuyenmoc2k4.oz_food.models.CartItem;
import com.tuyenmoc2k4.oz_food.models.Order;
import com.tuyenmoc2k4.oz_food.utils.CartManager;
import com.tuyenmoc2k4.oz_food.utils.OrderManager;
import com.tuyenmoc2k4.oz_food.utils.SessionManager;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.Manifest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.util.Log;

public class CheckoutActivity extends AppCompatActivity {
    private EditText etAddress, etPhone, etNote;
    private RadioGroup rgDeliveryTime, rgPaymentMethod;
    private RadioButton rbDeliverNow, rbSchedule, rbCash, rbCard, rbEWallet, rbBank;
    private LinearLayout orderItemsContainer;
    private TextView tvSubtotal, tvDeliveryFee, tvTotal;
    private MaterialButton btnPlaceOrder;
    private MaterialButton btnLocate;
    private ChipGroup cgBanks;

    private CartManager cartManager;
    private SessionManager sessionManager;
    private OrderManager orderManager;

    private static final int REQ_LOCATION = 2010;
    private final ExecutorService bg = Executors.newSingleThreadExecutor();
    private ApiService apiService;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        cartManager = new CartManager(this);
        sessionManager = new SessionManager(this);
        orderManager = new OrderManager(this);
        apiService = ApiClient.getClient().create(ApiService.class);

        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);
        etNote = findViewById(R.id.etNote);
        rgDeliveryTime = findViewById(R.id.rgDeliveryTime);
        rbDeliverNow = findViewById(R.id.rbDeliverNow);
        rbSchedule = findViewById(R.id.rbSchedule);
        rgPaymentMethod = findViewById(R.id.rgPaymentMethod);
        rbCash = findViewById(R.id.rbCash);
        rbCard = findViewById(R.id.rbCard);
        rbEWallet = findViewById(R.id.rbEWallet);
        rbBank = findViewById(R.id.rbBank);
        cgBanks = findViewById(R.id.cgBanks);
        orderItemsContainer = findViewById(R.id.orderItemsContainer);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDeliveryFee = findViewById(R.id.tvDeliveryFee);
        tvTotal = findViewById(R.id.tvTotal);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        btnLocate = findViewById(R.id.btnLocate);

        // Prefill address/phone if available
        String userPhone = sessionManager.getUserPhone();
        if (userPhone != null && !userPhone.isEmpty()) etPhone.setText(userPhone);
        // No address in SessionManager model yet; leave for user input

        rbDeliverNow.setChecked(true);
        rbCash.setChecked(true);

        // Toggle bank chips visibility based on selected payment method
        rgPaymentMethod.setOnCheckedChangeListener((group, checkedId) -> {
            if (rbBank != null && checkedId == rbBank.getId()) {
                if (cgBanks != null) cgBanks.setVisibility(View.VISIBLE);
            } else {
                if (cgBanks != null) {
                    cgBanks.setVisibility(View.GONE);
                    cgBanks.clearCheck();
                }
            }
        });

        bindOrderSummary();

        btnLocate.setOnClickListener(v -> tryLocate());

        btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void placeOrder() {
        if (cartManager.getTotalQuantity() == 0) {
            Toast.makeText(this, "Giỏ hàng trống", Toast.LENGTH_SHORT).show();
            return;
        }
        // Minimal validation
        if (etAddress.getText().toString().trim().isEmpty()) {
            etAddress.setError("Vui lòng nhập địa chỉ giao hàng");
            etAddress.requestFocus();
            return;
        }
        if (etPhone.getText().toString().trim().isEmpty()) {
            etPhone.setError("Vui lòng nhập số điện thoại");
            etPhone.requestFocus();
            return;
        }

        // Call backend to create order on MongoDB
        String bearer = sessionManager.getBearerToken();
        if (bearer == null) {
            Toast.makeText(this, "Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại.", Toast.LENGTH_LONG).show();
            startActivity(new android.content.Intent(this, LoginActivity.class));
            return;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("address", etAddress.getText().toString().trim());
        body.put("phone", etPhone.getText().toString().trim());
        body.put("note", etNote.getText().toString().trim());
        String paymentMethod;
        String bankCode = null;
        if (rbCash.isChecked()) {
            paymentMethod = "cod";
        } else if (rbBank != null && rbBank.isChecked()) {
            paymentMethod = "bank";
            // Resolve selected bank code from chips
            if (cgBanks != null) {
                int checked = cgBanks.getCheckedChipId();
                if (checked != View.NO_ID) {
                    Chip ch = cgBanks.findViewById(checked);
                    if (ch != null) {
                        String label = String.valueOf(ch.getText());
                        // Map common labels to codes
                        if (label.contains("Vietcombank")) bankCode = "VCB";
                        else if (label.contains("Techcombank")) bankCode = "TCB";
                        else if (label.equalsIgnoreCase("ACB")) bankCode = "ACB";
                        else if (label.equalsIgnoreCase("BIDV")) bankCode = "BIDV";
                        else if (label.contains("Vietin")) bankCode = "VTB";
                        else if (label.equalsIgnoreCase("MB")) bankCode = "MB";
                        else bankCode = label;
                    }
                }
            }
            if (bankCode == null || bankCode.trim().isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ngân hàng", Toast.LENGTH_SHORT).show();
                btnPlaceOrder.setEnabled(true);
                return;
            }
        } else {
            // card or ewallet treated as online for now
            paymentMethod = "online";
        }
        body.put("paymentMethod", paymentMethod);
        if (bankCode != null) body.put("bankCode", bankCode);
        body.put("deliveryOption", rbDeliverNow.isChecked() ? "now" : "schedule");
        body.put("subtotal", cartManager.getSubtotal());
        body.put("deliveryFee", cartManager.getDeliveryFee());
        body.put("total", cartManager.getTotal());
        List<Map<String, Object>> itemsBody = new ArrayList<>();
        for (CartItem it : cartManager.getCartItems()) {
            Map<String, Object> m = new HashMap<>();
            m.put("foodId", it.getFoodId());
            m.put("quantity", it.getQuantity());
            itemsBody.add(m);
        }
        body.put("items", itemsBody);

        btnPlaceOrder.setEnabled(false);
        // Sync local cart -> server cart, then create order
        bg.execute(() -> {
            boolean syncOk = true;
            try {
                // 1) Clear server cart to avoid duplicates
                Response<ResponseBody> clearRes = apiService.clearCart(bearer).execute();
                // 2) Push each item
                for (CartItem it : cartManager.getCartItems()) {
                    Map<String, Object> addBody = new HashMap<>();
                    addBody.put("foodId", it.getFoodId());
                    addBody.put("quantity", it.getQuantity());
                    Response<ResponseBody> addRes = apiService.addToCart(bearer, addBody).execute();
                    if (!addRes.isSuccessful()) {
                        syncOk = false;
                        break;
                    }
                }
            } catch (Exception e) {
                syncOk = false;
            }

            if (!syncOk) {
                runOnUiThread(() -> {
                    btnPlaceOrder.setEnabled(true);
                    Toast.makeText(CheckoutActivity.this, "Không đồng bộ được giỏ hàng với server", Toast.LENGTH_LONG).show();
                });
                return;
            }

            // 3) Create order on server
            try {
                Response<ResponseBody> createRes = apiService.createOrder(bearer, body).execute();
                if (createRes.isSuccessful()) {
                    runOnUiThread(() -> {
                        // Keep local copy for Orders screen
                        Order order = new Order();
                        String orderId = "OZ" + System.currentTimeMillis()%1000000;
                        order.setId(orderId);
                        order.setCreatedAt(System.currentTimeMillis());
                        List<CartItem> items = cartManager.getCartItems();
                        order.setItems(items);
                        order.setSubtotal(cartManager.getSubtotal());
                        order.setDeliveryFee(cartManager.getDeliveryFee());
                        order.setTotal(cartManager.getTotal());
                        order.setRestaurantName(items.isEmpty() ? "Đơn hàng" : items.get(0).getName());
                        order.setStatus(Order.Status.PENDING);
                        order.setAddress(etAddress.getText().toString().trim());
                        order.setPhone(etPhone.getText().toString().trim());
                        try {
                            String resp = createRes.body() != null ? createRes.body().string() : null;
                            if (resp != null) {
                                org.json.JSONObject obj = new org.json.JSONObject(resp);
                                if (obj.has("order")) {
                                    org.json.JSONObject ord = obj.getJSONObject("order");
                                    if (ord.has("_id")) order.setServerId(ord.getString("_id"));
                                }
                            }
                        } catch (Exception ignored) {}
                        orderManager.add(order);

                        cartManager.clearCart();
                        btnPlaceOrder.setEnabled(true);
                        Toast.makeText(CheckoutActivity.this, "Đặt hàng thành công", Toast.LENGTH_LONG).show();
                        startActivity(new android.content.Intent(CheckoutActivity.this, OrdersActivity.class));
                        finish();
                    });
                } else {
                    String serverMsg = "";
                    try { if (createRes.errorBody() != null) serverMsg = createRes.errorBody().string(); } catch (Exception ignored) {}
                    String finalServerMsg = serverMsg;
                    runOnUiThread(() -> {
                        btnPlaceOrder.setEnabled(true);
                        try {
                            String reqJson = new com.google.gson.Gson().toJson(body);
                            Log.e("Checkout", "CreateOrder HTTP " + createRes.code() + "\nRequest: " + reqJson + "\nServer: " + finalServerMsg);
                        } catch (Exception ignored) {}
                        Toast.makeText(CheckoutActivity.this, "Tạo đơn hàng thất bại (" + createRes.code() + ")\n" + finalServerMsg, Toast.LENGTH_LONG).show();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnPlaceOrder.setEnabled(true);
                    Toast.makeText(CheckoutActivity.this, "Lỗi mạng: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void tryLocate() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION);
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
                Geocoder geocoder = new Geocoder(CheckoutActivity.this, java.util.Locale.getDefault());
                java.util.List<Address> list = geocoder.getFromLocation(fLoc.getLatitude(), fLoc.getLongitude(), 1);
                if (list != null && !list.isEmpty()) {
                    String line = list.get(0).getAddressLine(0);
                    runOnUiThread(() -> etAddress.setText(line));
                } else {
                    runOnUiThread(() -> Toast.makeText(CheckoutActivity.this, "Không tìm được địa chỉ từ vị trí", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(CheckoutActivity.this, "Lỗi định vị: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                tryLocate();
            } else {
                Toast.makeText(this, "Bạn đã từ chối quyền vị trí", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void bindOrderSummary() {
        orderItemsContainer.removeAllViews();
        List<CartItem> items = cartManager.getCartItems();
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        nf.setMaximumFractionDigits(0);
        nf.setGroupingUsed(true);

        for (CartItem item : items) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));

            TextView left = new TextView(this);
            left.setText(item.getName() + " x" + item.getQuantity());
            left.setTextColor(0xFF333333);
            left.setTextSize(14);
            LinearLayout.LayoutParams lpLeft = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            left.setLayoutParams(lpLeft);

            TextView right = new TextView(this);
            right.setText(nf.format(item.getTotalPrice()) + "đ");
            right.setTextColor(0xFF333333);
            right.setTextSize(14);

            row.addView(left);
            row.addView(right);

            orderItemsContainer.addView(row);
        }

        double subtotal = cartManager.getSubtotal();
        double delivery = cartManager.getDeliveryFee();
        double total = cartManager.getTotal();

        tvSubtotal.setText(nf.format(subtotal) + "đ");
        tvDeliveryFee.setText(nf.format(delivery) + "đ");
        tvTotal.setText(nf.format(total) + "đ");
        btnPlaceOrder.setText("Đặt hàng - " + nf.format(total) + "đ");
    }
}

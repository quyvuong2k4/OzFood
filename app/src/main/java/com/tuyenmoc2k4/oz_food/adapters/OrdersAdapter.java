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
import com.tuyenmoc2k4.oz_food.models.CartItem;
import com.tuyenmoc2k4.oz_food.models.Order;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.VH> {
    private final List<Order> data = new ArrayList<>();
    public interface OnOrderClickListener { void onOrderClick(Order order); }
    private OnOrderClickListener listener;

    public OrdersAdapter() {}
    public OrdersAdapter(OnOrderClickListener l) { this.listener = l; }
    public void setOnOrderClickListener(OnOrderClickListener l) { this.listener = l; }

    public void setData(List<Order> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Order o = data.get(position);
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi","VN"));
        nf.setMaximumFractionDigits(0);
        nf.setGroupingUsed(true);

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault());
        h.tvOrderId.setText("#" + o.getId());
        h.tvDatetime.setText(sdf.format(new Date(o.getCreatedAt())));
        h.tvRestaurant.setText(o.getRestaurantName());
        h.tvTotal.setText(nf.format(o.getTotal()) + "đ");

        // status styling
        switch (o.getStatus()) {
            case PENDING:
                h.tvStatus.setText("Chờ xác nhận");
                h.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
                h.tvStatus.setTextColor(0xFF8C6200);
                break;
            case SHIPPING:
                h.tvStatus.setText("Đang giao");
                h.tvStatus.setBackgroundResource(R.drawable.bg_status_shipping);
                h.tvStatus.setTextColor(0xFF6A3CC3);
                break;
            case COMPLETED:
                h.tvStatus.setText("Hoàn thành");
                h.tvStatus.setBackgroundResource(R.drawable.bg_status_completed);
                h.tvStatus.setTextColor(0xFF0B8A4E);
                break;
        }

        // show up to 3 thumbnails from items
        ImageView[] slots = new ImageView[]{ h.ivThumb, h.ivThumb2, h.ivThumb3 };
        for (int i = 0; i < slots.length; i++) {
            if (i == 0) continue; // first is always visible in layout
            slots[i].setVisibility(View.GONE);
        }
        if (o.getItems() != null && !o.getItems().isEmpty()) {
            int count = Math.min(o.getItems().size(), 3);
            for (int i = 0; i < count; i++) {
                CartItem it = o.getItems().get(i);
                ImageView target = slots[i];
                if (i > 0) target.setVisibility(View.VISIBLE);
                if (it.getImage() != null && !it.getImage().isEmpty()) {
                    Glide.with(h.itemView.getContext())
                            .load(it.getImage())
                            .placeholder(R.drawable.food_placeholder)
                            .error(R.drawable.food_placeholder)
                            .centerCrop()
                            .into(target);
                } else {
                    target.setImageResource(R.drawable.food_placeholder);
                }
            }
        } else {
            h.ivThumb.setImageResource(R.drawable.food_placeholder);
        }

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOrderClick(o);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvStatus, tvDatetime, tvRestaurant, tvTotal;
        ImageView ivThumb, ivThumb2, ivThumb3;
        VH(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDatetime = itemView.findViewById(R.id.tvDatetime);
            tvRestaurant = itemView.findViewById(R.id.tvRestaurant);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            ivThumb2 = itemView.findViewById(R.id.ivThumb2);
            ivThumb3 = itemView.findViewById(R.id.ivThumb3);
        }
    }
}

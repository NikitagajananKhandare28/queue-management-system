package com.restaurant.foodorder;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder> {

    public interface OnStatusChangeListener {
        void onStatusChange(String orderId, String newStatus);
    }

    private List<Order> orderList;
    private final OnStatusChangeListener listener;

    public AdminOrderAdapter(List<Order> orderList, OnStatusChangeListener listener) {
        this.orderList = new ArrayList<>(orderList);
        this.listener  = listener;
    }

    public void updateOrders(List<Order> newOrders) {
        this.orderList = new ArrayList<>(newOrders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        // Queue number
        holder.tvQueue.setText("Queue #" + (position + 1));

        // Customer name
        String name = order.getUserName() != null ? order.getUserName() : "Customer";
        holder.tvUser.setText("👤 " + name);

        // Order time
        if (order.getCreatedAt() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            holder.tvTime.setText(sdf.format(order.getCreatedAt()));
        }

        // Items summary
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (Map<String, Object> item : order.getItems()) {
                String itemName = (String) item.get("name");
                Object qty      = item.get("quantity");
                if (itemName != null) {
                    sb.append(itemName).append(" × ").append(qty).append("  ");
                }
            }
            holder.tvItems.setText(sb.toString().trim());
        }

        // Total amount
        holder.tvAmount.setText("₹ " + String.format("%.2f", order.getTotalAmount()));

        // Estimated wait time
        long waitMins = order.getEstimatedTime();
        holder.tvWaitTime.setText("⏱ Wait: " + waitMins + " min");

        // People ahead
        int ahead = Math.max(0, (int) order.getQueuePosition() - 1);
        if (ahead == 0) {
            holder.tvPeopleAhead.setText("🎉 Next in queue!");
        } else {
            holder.tvPeopleAhead.setText("👥 " + ahead + " "
                    + (ahead == 1 ? "person" : "people") + " ahead");
        }

        // Status badge
        String status = order.getStatus() != null ? order.getStatus() : "PENDING";
        holder.tvStatus.setText(status.replace("_", " "));
        applyStatusBadgeColor(holder.tvStatus, status);

        // Payment method
        String payment = order.getPaymentMethod();
        if (payment != null && !payment.isEmpty()) {
            if (payment.equalsIgnoreCase("CASH_ON_COUNTER")) {
                holder.tvPaymentMethod.setText("💵 Payment: Cash on Counter");
            } else if (payment.equalsIgnoreCase("ONLINE")) {
                holder.tvPaymentMethod.setText("💳 Payment: Online");
            } else {
                holder.tvPaymentMethod.setText("💳 Payment: " + payment);
            }
        } else {
            holder.tvPaymentMethod.setText("💳 Payment: Not specified");
        }

        // Payment status
        String payStatus = order.getPaymentStatus();
        if (payStatus != null && !payStatus.isEmpty()) {
            switch (payStatus) {
                case "PAID":
                    holder.tvPaymentMethod.append("  ✅ Paid");
                    break;
                case "PENDING":
                    holder.tvPaymentMethod.append("  ⏳ Pending");
                    break;
                case "FAILED":
                    holder.tvPaymentMethod.append("  ❌ Failed");
                    break;
            }
        }

        // Action button
        applyActionButton(holder.btnAction, order, status);
    }

    private void applyStatusBadgeColor(TextView tv, String status) {
        int color;
        switch (status) {
            case "IN_PROGRESS": color = Color.parseColor("#2196F3"); break;
            case "READY":       color = Color.parseColor("#9C27B0"); break;
            case "COMPLETED":   color = Color.parseColor("#4CAF50"); break;
            default:            color = Color.parseColor("#FF9800"); break;
        }
        tv.getBackground().setTint(color);
    }

    private void applyActionButton(Button btn, Order order, String status) {
        btn.setOnClickListener(null);

        switch (status) {
            case "PENDING":
                btn.setText("▶ Start Preparing");
                btn.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                Color.parseColor("#FF9800")));
                btn.setVisibility(View.VISIBLE);
                btn.setOnClickListener(v ->
                        listener.onStatusChange(order.getOrderId(), "IN_PROGRESS"));
                break;

            case "IN_PROGRESS":
                btn.setText("✅ Mark Ready");
                btn.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                Color.parseColor("#2196F3")));
                btn.setVisibility(View.VISIBLE);
                btn.setOnClickListener(v ->
                        listener.onStatusChange(order.getOrderId(), "READY"));
                break;

            case "READY":
                btn.setText("🏁 Complete");
                btn.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                Color.parseColor("#4CAF50")));
                btn.setVisibility(View.VISIBLE);
                btn.setOnClickListener(v ->
                        listener.onStatusChange(order.getOrderId(), "COMPLETED"));
                break;

            default:
                btn.setVisibility(View.GONE);
                break;
        }
    }

    @Override
    public int getItemCount() { return orderList.size(); }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvQueue, tvUser, tvTime, tvStatus, tvItems,
                tvAmount, tvWaitTime, tvPeopleAhead, tvPaymentMethod;
        Button   btnAction;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQueue         = itemView.findViewById(R.id.tvAdminOrderQueue);
            tvUser          = itemView.findViewById(R.id.tvAdminOrderUser);
            tvTime          = itemView.findViewById(R.id.tvAdminOrderTime);
            tvStatus        = itemView.findViewById(R.id.tvAdminOrderStatus);
            tvItems         = itemView.findViewById(R.id.tvAdminOrderItems);
            tvAmount        = itemView.findViewById(R.id.tvAdminOrderAmount);
            tvWaitTime      = itemView.findViewById(R.id.tvAdminWaitTime);
            tvPeopleAhead   = itemView.findViewById(R.id.tvPeopleAhead);
            tvPaymentMethod = itemView.findViewById(R.id.tvAdminPaymentMethod);
            btnAction       = itemView.findViewById(R.id.btnAdminOrderAction);
        }
    }
}
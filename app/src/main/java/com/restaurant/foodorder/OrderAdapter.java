package com.restaurant.foodorder;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    private final List<Order>          orders;
    private final OnOrderClickListener listener;


    public OrderAdapter(List<Order> orders, OnOrderClickListener listener) {
        this.orders   = orders;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Uses item_order_history.xml which has all required IDs
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_history, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Order o = orders.get(pos);

        String oid = o.getOrderId();
        if (h.tvOrderId != null)
            h.tvOrderId.setText("#" + (oid != null && oid.length() >= 8
                    ? oid.substring(0, 8).toUpperCase()
                    : (oid != null ? oid.toUpperCase() : "N/A")));

        if (h.tvTotal != null)
            h.tvTotal.setText("₹" + String.format("%.0f", o.getTotalAmount()));

        String status = o.getStatus() != null ? o.getStatus() : "PENDING";
        if (h.tvStatus != null) {
            h.tvStatus.setText(getStatusLabel(status));
            h.tvStatus.setBackgroundColor(Color.parseColor(getStatusColor(status)));
        }

        boolean active = "PENDING".equals(status) || "ACCEPTED".equals(status) || "PREPARING".equals(status);
        if (h.tvETA != null) {
            h.tvETA.setVisibility(active ? View.VISIBLE : View.GONE);
            // tvETAText is INSIDE tvETA LinearLayout — id exists in item_order_history.xml
            if (active && h.tvETAText != null)
                h.tvETAText.setText("ETA: ~" + o.getEstimatedTime() + " min  •  Queue: " + o.getQueuePosition());
        }

        if (h.btnTrack != null)
            h.btnTrack.setText("COMPLETED".equals(status) || "CANCELLED".equals(status)
                    ? "View Details" : "Track Order  →");

        h.itemView.setOnClickListener(v -> { if (listener != null) listener.onOrderClick(o); });
        if (h.btnTrack != null)
            h.btnTrack.setOnClickListener(v -> { if (listener != null) listener.onOrderClick(o); });
    }

    private String getStatusLabel(String s) {
        switch (s) {
            case "PENDING":   return "  Pending  ";
            case "ACCEPTED":  return "  Accepted  ";
            case "PREPARING": return "  Preparing  ";
            case "READY":     return "  Ready!  ";
            case "COMPLETED": return "  Completed  ";
            case "CANCELLED": return "  Cancelled  ";
            default:          return "  " + s + "  ";
        }
    }

    private String getStatusColor(String s) {
        switch (s) {
            case "PENDING":   return "#FF8F00";
            case "ACCEPTED":  return "#1565C0";
            case "PREPARING": return "#E65100";
            case "READY":     return "#2E7D32";
            case "COMPLETED": return "#4CAF50";
            case "CANCELLED": return "#B71C1C";
            default:          return "#9E9E9E";
        }
    }

    @Override public int getItemCount() { return orders.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView     tvOrderId, tvTotal, tvStatus, tvItems, tvDate, tvETAText, btnTrack;
        LinearLayout tvETA;

        ViewHolder(View v) {
            super(v);
            // All IDs exist in item_order_history.xml
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvTotal   = v.findViewById(R.id.tvTotal);
            tvStatus  = v.findViewById(R.id.tvStatus);
            tvItems   = v.findViewById(R.id.tvItems);
            tvDate    = v.findViewById(R.id.tvDate);
            tvETA     = v.findViewById(R.id.tvETA);       // LinearLayout
            tvETAText = v.findViewById(R.id.tvETAText);   // ✅ inside tvETA in XML
            btnTrack  = v.findViewById(R.id.btnTrack);
        }
    }
}
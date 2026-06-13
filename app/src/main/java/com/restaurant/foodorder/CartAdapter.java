package com.restaurant.foodorder;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface CartChangeListener {
        void onChanged();
    }

    private final List<FoodItem>     items;
    private final CartChangeListener listener;

    public CartAdapter(List<FoodItem> items, CartChangeListener listener) {
        this.items    = items;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        FoodItem item = items.get(pos);

        h.tvName.setText(item.getName());
        h.tvPrice.setText("₹" + String.format("%.0f", item.getPrice()) + " each");
        h.tvQuantity.setText(String.valueOf(item.getQuantity()));
        h.tvItemTotal.setText("₹" + String.format("%.0f", item.getPrice() * item.getQuantity()));
        h.tvVegDot.setText(item.isVeg() ? "🟢" : "🔴");

        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(h.itemView.getContext())
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.ic_food_placeholder)
                    .centerCrop()
                    .into(h.ivFood);
        }

        h.ivPlus.setOnClickListener(v -> {
            CartManager.getInstance().updateQuantity(item.getItemId(), item.getQuantity() + 1);
            notifyItemChanged(h.getAdapterPosition());
            listener.onChanged();
        });

        h.ivMinus.setOnClickListener(v -> {
            int newQty     = item.getQuantity() - 1;
            int currentPos = h.getAdapterPosition();
            CartManager.getInstance().updateQuantity(item.getItemId(), newQty);
            if (newQty <= 0) {
                notifyItemRemoved(currentPos);
                notifyItemRangeChanged(currentPos, items.size());
            } else {
                notifyItemChanged(currentPos);
            }
            listener.onChanged();
        });

        h.ivDelete.setOnClickListener(v -> {
            int currentPos = h.getAdapterPosition();
            CartManager.getInstance().removeItem(item.getItemId());
            notifyItemRemoved(currentPos);
            notifyItemRangeChanged(currentPos, items.size());
            listener.onChanged();
        });
    }

    @Override public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivFood, ivPlus, ivMinus, ivDelete;
        TextView  tvName, tvPrice, tvQuantity, tvItemTotal, tvVegDot;

        ViewHolder(View v) {
            super(v);
            // These IDs must match item_cart.xml exactly
            ivFood      = v.findViewById(R.id.ivFood);
            ivPlus      = v.findViewById(R.id.ivPlus);
            ivMinus     = v.findViewById(R.id.ivMinus);
            ivDelete    = v.findViewById(R.id.ivDelete);
            tvName      = v.findViewById(R.id.tvName);
            tvPrice     = v.findViewById(R.id.tvPrice);
            tvQuantity  = v.findViewById(R.id.tvQuantity);
            tvItemTotal = v.findViewById(R.id.tvItemTotal);
            tvVegDot    = v.findViewById(R.id.tvVegDot);
        }
    }
}
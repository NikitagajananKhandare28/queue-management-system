package com.restaurant.foodorder;

import android.content.Context;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

/**
 * FoodCardAdapter.java
 * ─────────────────────────────────────────────────────────────────────────
 * Powers both Popular Items and Full Menu RecyclerViews.
 *
 * Fixes:
 *  - Removed unused Utils import (compile error)
 *  - Shows green/red veg dot on the card
 *  - updateData() uses new list reference (no ConcurrentModificationException)
 *  - Proper null handling on all fields
 */
public class FoodCardAdapter extends RecyclerView.Adapter<FoodCardAdapter.VH> {

    public interface OnAddListener       { void onAdd(FoodItem item); }
    public interface OnItemClickListener { void onClick(FoodItem item); }

    private List<FoodItem>            data;
    private final Context             ctx;
    private final OnAddListener       onAdd;
    private final OnItemClickListener onClick;

    public FoodCardAdapter(Context ctx, List<FoodItem> data,
                           OnAddListener onAdd, OnItemClickListener onClick) {
        this.ctx     = ctx;
        this.data    = new ArrayList<>(data);
        this.onAdd   = onAdd;
        this.onClick = onClick;
    }

    public void updateData(List<FoodItem> newItems) {
        this.data = new ArrayList<>(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(ctx).inflate(R.layout.item_food, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        FoodItem item = data.get(pos);

        // Name
        h.tvFoodName.setText(item.getName() != null ? item.getName() : "");

        // Price
        h.tvFoodPrice.setText(item.getFormattedPrice());

        // Bestseller badge
        h.tvPopularBadge.setVisibility(item.isBestseller() ? View.VISIBLE : View.GONE);

        // Availability overlay
        boolean available = item.isAvailable();
        h.overlayUnavailable.setVisibility(available ? View.GONE : View.VISIBLE);
        h.ivAddToCart.setAlpha(available ? 1.0f : 0.4f);
        h.ivAddToCart.setEnabled(available);

        // Veg/Non-Veg dot indicator
        if (h.vegDotIndicator != null) {
            h.vegDotIndicator.setVisibility(View.VISIBLE);
            // Green for veg, red for non-veg
            h.vegDotIndicator.setBackgroundResource(R.drawable.bg_veg_dot);
            if (item.isVeg()) {
                h.vegDotIndicator.getBackground().setTint(Color.parseColor("#22C55E")); // green
            } else {
                h.vegDotIndicator.getBackground().setTint(Color.parseColor("#EF4444")); // red
            }
        }

        // Image
        String url = item.getImageUrl();
        if (url != null && !url.isEmpty()) {
            Glide.with(ctx)
                    .load(url)
                    .placeholder(R.drawable.ic_food_placeholder)
                    .error(R.drawable.ic_food_placeholder)
                    .centerCrop()
                    .into(h.ivFoodImage);
        } else {
            h.ivFoodImage.setImageResource(R.drawable.ic_food_placeholder);
        }

        // Listeners
        h.ivAddToCart.setOnClickListener(v -> { if (onAdd   != null) onAdd.onAdd(item); });
        h.itemView.setOnClickListener(v  -> { if (onClick != null) onClick.onClick(item); });
    }

    @Override
    public int getItemCount() { return data != null ? data.size() : 0; }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivFoodImage, ivAddToCart;
        TextView  tvFoodName, tvFoodPrice, tvPopularBadge;
        View      overlayUnavailable, vegDotIndicator;

        VH(View v) {
            super(v);
            ivFoodImage        = v.findViewById(R.id.ivFoodImage);
            ivAddToCart        = v.findViewById(R.id.ivAddToCart);
            tvFoodName         = v.findViewById(R.id.tvFoodName);
            tvFoodPrice        = v.findViewById(R.id.tvFoodPrice);
            tvPopularBadge     = v.findViewById(R.id.tvPopularBadge);
            overlayUnavailable = v.findViewById(R.id.overlayUnavailable);
            vegDotIndicator    = v.findViewById(R.id.vegDotIndicator);
        }
    }
}
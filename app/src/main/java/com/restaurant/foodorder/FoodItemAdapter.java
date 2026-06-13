package com.restaurant.foodorder;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class FoodItemAdapter extends RecyclerView.Adapter<FoodItemAdapter.ViewHolder> {

    private Context context;
    private List<FoodItem> foodItems;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onAddToCartClick(FoodItem item);
        void onItemClick(FoodItem item);
    }

    public FoodItemAdapter(Context context, List<FoodItem> foodItems, OnItemClickListener listener) {
        this.context = context;
        this.foodItems = foodItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_food, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        FoodItem item = foodItems.get(position);

        holder.name.setText(item.getName());
        holder.price.setText(item.getFormattedPrice());

        String imageUrl = item.getImageUrl();

        if (imageUrl != null && imageUrl.startsWith("http")) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.placeholder_image)
                    .into(holder.image);
        } else {
            holder.image.setImageResource(R.drawable.placeholder_image);
        }

        // Availability overlay
        if (item.isAvailable()) {
            holder.unavailableOverlay.setVisibility(View.GONE);
        } else {
            holder.unavailableOverlay.setVisibility(View.VISIBLE);
        }

        holder.addBtn.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddToCartClick(item);
            }
        });

        holder.card.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return foodItems.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        CardView card;
        ImageView image;
        ImageView addBtn;
        TextView name;
        TextView price;
        View unavailableOverlay;

        ViewHolder(View itemView) {
            super(itemView);

            card = itemView.findViewById(R.id.cardView);
            image = itemView.findViewById(R.id.ivFoodImage);
            name = itemView.findViewById(R.id.tvFoodName);
            price = itemView.findViewById(R.id.tvFoodPrice);
            addBtn = itemView.findViewById(R.id.ivAddToCart);
            unavailableOverlay = itemView.findViewById(R.id.overlayUnavailable);
        }
    }
}
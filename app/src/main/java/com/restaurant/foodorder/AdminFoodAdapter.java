package com.restaurant.foodorder;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

/**
 * AdminFoodAdapter.java  — NEW FILE
 * Used inside AdminDashboardActivity to list food items with
 * toggle available / toggle bestseller / delete controls.
 *
 * Layout used: res/layout/item_admin_food.xml  (provided separately)
 */
public class AdminFoodAdapter extends RecyclerView.Adapter<AdminFoodAdapter.VH> {

    private final List<FoodItem> items;
    private final FirebaseFirestore db;

    public AdminFoodAdapter(List<FoodItem> items, FirebaseFirestore db) {
        this.items = items;
        this.db    = db;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_food, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        FoodItem item = items.get(pos);

        h.tvName.setText(item.getName());
        h.tvPrice.setText("₹" + String.format("%.0f", item.getPrice()));

        // Prevent listener from firing during bind
        h.switchAvailable.setOnCheckedChangeListener(null);
        h.switchBestseller.setOnCheckedChangeListener(null);

        h.switchAvailable.setChecked(item.isAvailable());
        h.switchBestseller.setChecked(item.isBestseller());

        // Toggle available
        h.switchAvailable.setOnCheckedChangeListener((btn, checked) ->
                db.collection("foodItems").document(item.getItemId())
                        .update("available", checked));

        // Toggle bestseller (popular)
        h.switchBestseller.setOnCheckedChangeListener((btn, checked) ->
                db.collection("foodItems").document(item.getItemId())
                        .update("bestseller", checked));

        // Delete
        h.btnDelete.setOnClickListener(v ->
                db.collection("foodItems").document(item.getItemId())
                        .delete());
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice;
        Switch switchAvailable, switchBestseller;
        TextView btnDelete;

        VH(View v) {
            super(v);
            tvName          = v.findViewById(R.id.tvAdminFoodName);
            tvPrice         = v.findViewById(R.id.tvAdminFoodPrice);
            switchAvailable = v.findViewById(R.id.switchAdminAvailable);
            switchBestseller= v.findViewById(R.id.switchAdminBestseller);
            btnDelete       = v.findViewById(R.id.btnAdminDeleteFood);
        }
    }
}
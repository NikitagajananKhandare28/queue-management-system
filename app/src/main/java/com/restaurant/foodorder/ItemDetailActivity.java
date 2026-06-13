package com.restaurant.foodorder;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * ItemDetailActivity.java
 * ─────────────────────────────────────────────────────────────────────────
 * Fixes:
 *  1. Veg tag now correctly shows "🟢 Veg" or "🔴 Non-Veg" based on isVeg()
 *     (was showing Non-Veg for veg items due to Firestore @PropertyName bug —
 *      fixed in FoodItem.java)
 *  2. isAvailable correctly shows "Add to Cart" when item is available
 *     (was always disabled — fixed by @PropertyName in FoodItem.java)
 *  3. addToCart() guards against null currentItem
 *  4. Dead fields tvVegLabel / vegIndicator removed
 */
public class ItemDetailActivity extends AppCompatActivity {

    private ImageView    ivFood;
    private TextView     tvName, tvDescription, tvPrice, tvCategory,
            tvAvailability, tvRating, tvVegTag;
    private Button       btnAddToCart;
    private LinearLayout btnMinus, btnPlus;
    private TextView     tvQty;
    private ProgressBar  progressBar;

    private FoodItem currentItem;
    private int      quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        String itemId = getIntent().getStringExtra("itemId");
        if (itemId == null || itemId.isEmpty()) { finish(); return; }

        bindViews();
        loadItem(itemId);
    }

    private void bindViews() {
        ivFood          = findViewById(R.id.ivItemDetailImage);
        tvName          = findViewById(R.id.tvItemDetailName);
        tvDescription   = findViewById(R.id.tvItemDetailDescription);
        tvPrice         = findViewById(R.id.tvItemDetailPrice);
        tvCategory      = findViewById(R.id.tvItemDetailCategory);
        tvAvailability  = findViewById(R.id.tvItemAvailability);
        tvRating        = findViewById(R.id.tvItemDetailRating);
        tvVegTag        = findViewById(R.id.tvVegTag);
        progressBar     = findViewById(R.id.progressBar);
        btnAddToCart    = findViewById(R.id.btnItemAddToCart);
        btnMinus        = findViewById(R.id.btnItemMinus);
        btnPlus         = findViewById(R.id.btnItemPlus);
        tvQty           = findViewById(R.id.tvItemQty);

        View backBtn = findViewById(R.id.ivItemDetailBack);
        if (backBtn != null) backBtn.setOnClickListener(v -> finish());

        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) { quantity--; tvQty.setText(String.valueOf(quantity)); }
        });
        btnPlus.setOnClickListener(v -> {
            quantity++;
            tvQty.setText(String.valueOf(quantity));
        });
    }

    private void loadItem(String itemId) {
        progressBar.setVisibility(View.VISIBLE);
        FirebaseFirestore.getInstance()
                .collection("foodItems").document(itemId)
                .get()
                .addOnSuccessListener(snap -> {
                    progressBar.setVisibility(View.GONE);
                    if (!snap.exists()) { showError("Item not found."); return; }
                    currentItem = snap.toObject(FoodItem.class);
                    if (currentItem == null) { showError("Failed to load item."); return; }
                    currentItem.setItemId(snap.getId());
                    populateUI();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    showError("Network error. Please try again.");
                });
    }

    private void populateUI() {
        tvName.setText(currentItem.getName() != null ? currentItem.getName() : "");

        tvDescription.setText(
                currentItem.getDescription() != null ? currentItem.getDescription() : "");

        tvPrice.setText("₹" + String.format("%.0f", currentItem.getPrice()));

        tvCategory.setText(
                currentItem.getCategory() != null ? currentItem.getCategory() : "");

        tvRating.setText("⭐ " + currentItem.getRating()
                + " (" + currentItem.getReviewCount() + " reviews)");

        // ✅ FIXED: isVeg() now correctly reads from Firestore via @PropertyName
        if (currentItem.isVeg()) {
            tvVegTag.setText("🟢 Veg");
            tvVegTag.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            tvVegTag.setText("🔴 Non-Veg");
            tvVegTag.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }

        // ✅ FIXED: isAvailable() now correctly reads from Firestore via @PropertyName
        if (currentItem.isAvailable()) {
            tvAvailability.setText("✓ Available");
            tvAvailability.setTextColor(
                    getResources().getColor(android.R.color.holo_green_dark));
            btnAddToCart.setEnabled(true);
            btnAddToCart.setText("ADD TO CART");
        } else {
            tvAvailability.setText("✗ Not Available");
            tvAvailability.setTextColor(
                    getResources().getColor(android.R.color.holo_red_dark));
            btnAddToCart.setEnabled(false);
            btnAddToCart.setText("NOT AVAILABLE");
        }

        // Image
        String url = currentItem.getImageUrl();
        if (url != null && !url.isEmpty()) {
            Glide.with(this)
                    .load(url)
                    .placeholder(R.drawable.ic_food_placeholder)
                    .error(R.drawable.ic_food_placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(ivFood);
        }

        btnAddToCart.setOnClickListener(v -> addToCart());
    }

    private void addToCart() {
       if (currentItem == null) return;
        for (int i = 0; i < quantity; i++) {
            CartManager.getInstance().addItem(currentItem);
        }
        String msg = quantity + "× " + currentItem.getName() + " added to cart! 🛒";

        // 5.5-second green Snackbar (matches your home screen snackbar style)
        com.google.android.material.snackbar.Snackbar snackbar =
            com.google.android.material.snackbar.Snackbar.make(
                                   findViewById(android.R.id.content), msg, 5500);

        android.view.View snackView = snackbar.getView();
        snackView.setBackgroundColor(android.graphics.Color.parseColor("#2E7D32"));

        android.widget.TextView tv = snackView.findViewById(
                           com.google.android.material.R.id.snackbar_text);
        tv.setTextColor(android.graphics.Color.WHITE);
        tv.setTextSize(14f);

        snackbar.show();

        // Go back after snackbar shows
        new android.os.Handler(android.os.Looper.getMainLooper())
                          .postDelayed(this::finish, 1000);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        finish();
    }
}
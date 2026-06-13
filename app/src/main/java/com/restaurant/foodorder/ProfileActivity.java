package com.restaurant.foodorder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import de.hdodenhof.circleimageview.CircleImageView;
import com.google.firebase.firestore.DocumentSnapshot;

/**
 * ProfileActivity.java
 * ─────────────────────────────────────────────────────────────────────────
 * REPLACES the old "Coming Soon" placeholder entirely.
 * Uses your existing activity_profile.xml — NO XML changes needed.
 *
 * IDs used (all already exist in your activity_profile.xml):
 *  - ivProfileAvatar, tvProfileName, tvProfilePhone
 *  - tvStatOrders, tvStatFavourites, tvStatSpent
 *  - rowEditProfile, rowMyOrders, rowFavourites, rowLogout
 *  - btnBackProfile, switchNotifications, btnEditPhoto
 */
public class ProfileActivity extends AppCompatActivity {

    private CircleImageView ivProfileAvatar;
    private TextView tvProfileName, tvProfilePhone;
    private TextView tvStatOrders, tvStatFavourites, tvStatSpent;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile); // your existing XML

        mAuth = FirebaseAuth.getInstance();
        db    = FirebaseFirestore.getInstance();

        bindViews();
        loadProfile();
        loadStats();
        setupClickListeners();
    }

    // ─────────────────────────────────────────────────────────────
    //  BIND — all IDs come from your existing activity_profile.xml
    // ─────────────────────────────────────────────────────────────
    private void bindViews() {
        ivProfileAvatar  = findViewById(R.id.ivProfileAvatar);
        tvProfileName    = findViewById(R.id.tvProfileName);
        tvProfilePhone   = findViewById(R.id.tvProfilePhone);
        tvStatOrders     = findViewById(R.id.tvStatOrders);
        tvStatFavourites = findViewById(R.id.tvStatFavourites);
        tvStatSpent      = findViewById(R.id.tvStatSpent);
    }

    // ─────────────────────────────────────────────────────────────
    //  LOAD PROFILE from Firestore  →  users/{uid}
    // ─────────────────────────────────────────────────────────────
    private void loadProfile() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        db.collection("users").document(user.getUid())
                .get()
                .addOnSuccessListener(snap -> {
                    if (!snap.exists()) return;

                    // Name
                    String name = snap.getString("name");
                    tvProfileName.setText(name != null && !name.isEmpty() ? name : "User");

                    // Phone
                    String phone = snap.getString("phone");
                    tvProfilePhone.setText(phone != null && !phone.isEmpty()
                            ? phone : user.getEmail());

                    // Photo
                    String photoUrl = snap.getString("photoUrl");
                    if (photoUrl != null && !photoUrl.isEmpty()) {
                        Glide.with(this)
                                .load(photoUrl)
                                .placeholder(R.drawable.ic_default_avatar)
                                .circleCrop()
                                .into(ivProfileAvatar);
                    }
                });
    }

    // ─────────────────────────────────────────────────────────────
    //  LOAD STATS — order count and total spent from Firestore
    //  orders/{uid}/userOrders collection
    // ─────────────────────────────────────────────────────────────
    private void loadStats() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        db.collection("orders")
                .whereEqualTo("userId", user.getUid())
                .get()
                .addOnSuccessListener(snap -> {
                    int count = snap.size();
                    double total = 0;
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        Double amt = doc.getDouble("totalAmount");
                        if (amt != null) total += amt;
                    }
                    tvStatOrders.setText(String.valueOf(count));
                    tvStatSpent.setText("₹" + String.format("%.0f", total));
                })
                .addOnFailureListener(e -> {
                    tvStatOrders.setText("0");
                    tvStatSpent.setText("₹0");
                });
    }

    // ─────────────────────────────────────────────────────────────
    //  CLICK LISTENERS — row IDs from your existing XML
    // ─────────────────────────────────────────────────────────────
    private void setupClickListeners() {

        // Back button
        findViewById(R.id.btnBackProfile).setOnClickListener(v -> finish());

        // Edit photo badge
        findViewById(R.id.btnEditPhoto).setOnClickListener(v ->
                Toast.makeText(this, "Edit photo — coming soon", Toast.LENGTH_SHORT).show());

        // Edit Profile row
        findViewById(R.id.rowEditProfile).setOnClickListener(v ->
                Toast.makeText(this, "Edit Profile — coming soon", Toast.LENGTH_SHORT).show());

        // My Orders row → opens OrderHistoryActivity (already in your manifest)
        findViewById(R.id.rowMyOrders).setOnClickListener(v ->
                startActivity(new Intent(this, OrderHistoryActivity.class)));

        // Favourites row
        findViewById(R.id.rowFavourites).setOnClickListener(v ->
                Toast.makeText(this, "Favourites — coming soon", Toast.LENGTH_SHORT).show());

        // Logout row
        findViewById(R.id.rowLogout).setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
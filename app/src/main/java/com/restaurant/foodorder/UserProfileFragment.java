package com.restaurant.foodorder;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class UserProfileFragment extends Fragment {

    // ✅ FIXED: only declare IDs that actually exist in fragment_user_profile.xml
    private TextView tvName, tvEmail, tvPhone, tvInitial;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_user_profile, container, false);

        // ✅ FIXED: removed ivAvatar, tvAddress, btnEditProfile, btnOrderHistory,
        //           btnLogout, btnAdminPanel — these IDs don't exist in the layout.
        //           Using menuXxx IDs that ARE in fragment_user_profile.xml instead.
        tvName    = view.findViewById(R.id.tvName);
        tvEmail   = view.findViewById(R.id.tvEmail);
        tvPhone   = view.findViewById(R.id.tvPhone);
        tvInitial = view.findViewById(R.id.tvInitial);

        loadUserData();

        // My Orders
        view.findViewById(R.id.menuMyOrders).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity)
                ((MainActivity) getActivity()).navigateTo(R.id.nav_orders);
        });

        // Edit Profile
        view.findViewById(R.id.menuEditProfile).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), ProfileActivity.class)));

        // Addresses
        view.findViewById(R.id.menuAddresses).setOnClickListener(v ->
                Toast.makeText(getContext(), "Addresses coming soon", Toast.LENGTH_SHORT).show());

        // Help
        view.findViewById(R.id.menuHelp).setOnClickListener(v ->
                Toast.makeText(getContext(), "Help & Support coming soon", Toast.LENGTH_SHORT).show());

        // Logout
        view.findViewById(R.id.menuLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            CartManager.getInstance().clearCart();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    private void loadUserData() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String email = user.getEmail() != null ? user.getEmail() : "";
        if (tvEmail != null) tvEmail.setText(email);

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener((DocumentSnapshot doc) -> {
                    String name  = doc.exists() ? doc.getString("name")  : null;
                    String phone = doc.exists() ? doc.getString("phone") : null;

                    if (name != null && !name.isEmpty()) {
                        if (tvName    != null) tvName.setText(name);
                        if (tvInitial != null)
                            tvInitial.setText(String.valueOf(name.charAt(0)).toUpperCase());
                    } else {
                        String fallback = user.getDisplayName() != null && !user.getDisplayName().isEmpty()
                                ? user.getDisplayName() : email.split("@")[0];
                        if (tvName    != null) tvName.setText(fallback);
                        if (tvInitial != null)
                            tvInitial.setText(fallback.isEmpty() ? "?"
                                    : String.valueOf(fallback.charAt(0)).toUpperCase());
                    }
                    if (tvPhone != null)
                        tvPhone.setText(phone != null && !phone.isEmpty() ? phone : "");
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Could not load profile", Toast.LENGTH_SHORT).show());
    }
}
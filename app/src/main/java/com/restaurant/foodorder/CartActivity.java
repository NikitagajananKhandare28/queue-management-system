package com.restaurant.foodorder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class CartActivity extends AppCompatActivity {

    private RecyclerView  rvCart;
    private TextView      subtotalText, taxText, deliveryText, totalText, btnCheckout;
    private View          emptyView;
    private CartAdapter   cartAdapter;
    private CartManager   cartManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartManager  = CartManager.getInstance();
        rvCart       = findViewById(R.id.rvCart);
        subtotalText = findViewById(R.id.tvSubtotal);
        taxText      = findViewById(R.id.tvTaxes);
        deliveryText = findViewById(R.id.tvDeliveryFee);
        totalText    = findViewById(R.id.tvGrandTotal);
        emptyView    = findViewById(R.id.emptyView);
        btnCheckout  = findViewById(R.id.btnCheckout);

        // ✅ FIXED: was new CartAdapter(this, list, listener) — removed extra "this"
        cartAdapter = new CartAdapter(cartManager.getCartItems(), this::updateUI);

        rvCart.setLayoutManager(new LinearLayoutManager(this));
        rvCart.setAdapter(cartAdapter);

        if (btnCheckout != null) {
            btnCheckout.setOnClickListener(v -> {
                if (cartManager.getCartItems().isEmpty()) return;
                Intent intent = new Intent(this, CheckoutActivity.class);
                intent.putExtra("cartTotal", cartManager.getTotal());
                startActivity(intent);
            });
        }
        updateUI();
    }

    private void updateUI() {
        if (cartAdapter != null) cartAdapter.notifyDataSetChanged();

        // ✅ FIXED: getSubtotal() and getTax() now exist in CartManager
        double sub      = cartManager.getSubtotal();
        double tax      = cartManager.getTax();
        double delivery = cartManager.getDeliveryFee();
        double total    = cartManager.getTotal();

        if (subtotalText != null) subtotalText.setText("₹" + String.format("%.0f", sub));
        if (taxText      != null) taxText.setText("₹"      + String.format("%.0f", tax));
        if (deliveryText != null) deliveryText.setText("₹" + String.format("%.0f", delivery));
        if (totalText    != null) totalText.setText("₹"    + String.format("%.0f", total));

        boolean empty = cartManager.getCartItems().isEmpty();
        if (rvCart    != null) rvCart.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (emptyView != null) emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}
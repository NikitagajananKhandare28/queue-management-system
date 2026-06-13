package com.restaurant.foodorder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

/**
 * OrderConfirmationActivity.java
 * ─────────────────────────────────────────────────────────────────────────
 * Shown after successful order placement (both Online and Cash).
 * Displays order ID, payment method, and status.
 * Navigates back to Home on button press.
 */
public class OrderConfirmationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmation);

        String orderId       = getIntent().getStringExtra("orderId");
        String paymentMethod = getIntent().getStringExtra("paymentMethod");
        String paymentStatus = getIntent().getStringExtra("paymentStatus");

        TextView tvOrderId       = findViewById(R.id.tvConfirmOrderId);
        TextView tvPaymentMethod = findViewById(R.id.tvConfirmPaymentMethod);
        TextView tvPaymentStatus = findViewById(R.id.tvConfirmPaymentStatus);
        TextView tvMessage       = findViewById(R.id.tvConfirmMessage);
        Button   btnGoHome       = findViewById(R.id.btnGoHome);

        // Order ID
        if (orderId != null)
            tvOrderId.setText("Order #" + orderId.substring(0, Math.min(8, orderId.length())).toUpperCase());

        // Payment method label
        if ("CASH_ON_COUNTER".equals(paymentMethod)) {
            tvPaymentMethod.setText("💵 Cash on Counter");
            tvMessage.setText("Your order is confirmed!\nPlease pay at the counter when your order is ready. 🙏");
        } else {
            tvPaymentMethod.setText("💳 Online Payment");
            tvMessage.setText("Payment successful!\nYour order is being prepared. 🍽️");
        }

        // Payment status badge
        if ("PAID".equals(paymentStatus)) {
            tvPaymentStatus.setText("✅ PAID");
            tvPaymentStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            tvPaymentStatus.setText("⏳ Pay at Counter");
            tvPaymentStatus.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
        }

        // Go to Home
        btnGoHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    // Prevent back press from going to checkout with empty cart
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
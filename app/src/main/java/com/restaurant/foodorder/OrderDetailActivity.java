package com.restaurant.foodorder;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class OrderDetailActivity extends AppCompatActivity {

    // Hero card views
    private TextView detailStatusText, tvEstimatedTime;
    private TextView detailQueueText, detailTotalText;
    private ImageView ivStatusIcon;

    // Bill summary
    private TextView tvDetailSubtotal, tvDetailTax, tvDetailTotal;

    // Progress step labels
    private TextView stepPlaced, stepPreparing, stepReady, stepCompleted;

    // Progress step circles (FrameLayouts)
    private FrameLayout circleStep1, circleStep2, circleStep3, circleStep4;

    // Connector lines
    private View line1, line2, line3;

    // Step icons inside circles
    private ImageView iconStep2, iconStep3, iconStep4;

    private ListenerRegistration orderListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        bindViews();

        // Back button
        findViewById(R.id.btnBackDetail).setOnClickListener(v -> finish());

        String orderId = getIntent().getStringExtra("orderId");
        if (orderId == null) {
            detailStatusText.setText("Order not found");
            return;
        }

        startLiveTracking(orderId);
    }

    private void bindViews() {
        detailStatusText  = findViewById(R.id.detailStatusText);
        tvEstimatedTime   = findViewById(R.id.tvEstimatedTime);
        detailQueueText   = findViewById(R.id.detailQueueText);
        detailTotalText   = findViewById(R.id.detailTotalText);
        ivStatusIcon      = findViewById(R.id.ivStatusIcon);

        tvDetailSubtotal  = findViewById(R.id.tvDetailSubtotal);
        tvDetailTax       = findViewById(R.id.tvDetailTax);
        tvDetailTotal     = findViewById(R.id.tvDetailTotal);

        stepPlaced        = findViewById(R.id.stepPlaced);
        stepPreparing     = findViewById(R.id.stepPreparing);
        stepReady         = findViewById(R.id.stepReady);
        stepCompleted     = findViewById(R.id.stepCompleted);

        line1             = findViewById(R.id.line1);
        line2             = findViewById(R.id.line2);
        line3             = findViewById(R.id.line3);
    }

    // ── LIVE REALTIME TRACKING ─────────────────────────────────────────────
    private void startLiveTracking(String orderId) {
        orderListener = FirebaseFirestore.getInstance()
                .collection("orders")
                .document(orderId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading order",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (snapshot != null && snapshot.exists()) {
                        Order order = snapshot.toObject(Order.class);
                        if (order != null) updateUI(order);
                    }
                });
    }

    // ── UPDATE ALL UI FROM ORDER ───────────────────────────────────────────
    private void updateUI(Order order) {

        // Use "status" field — this is what admin updates
        String status = order.getStatus() != null
                ? order.getStatus() : "PENDING";

        // ── Hero Card ──
        detailQueueText.setText("#" + order.getQueueNumber());
        detailTotalText.setText("₹" + String.format("%.0f", order.getTotalAmount()));

        // Wait time message
        int waitMins = order.getEstimatedTime();
        if (waitMins > 0) {
            tvEstimatedTime.setText("Ready in ~" + waitMins + " minutes");
        } else {
            tvEstimatedTime.setText("Preparing your order...");
        }

        // Status message + icon
        switch (status) {
            case "PENDING":
                detailStatusText.setText("⏳ Order received, waiting...");
                ivStatusIcon.setImageResource(R.drawable.ic_cooking);
                break;
            case "IN_PROGRESS":
                detailStatusText.setText("👨‍🍳 Chef is preparing your order!");
                ivStatusIcon.setImageResource(R.drawable.ic_cooking);
                break;
            case "READY":
                detailStatusText.setText("✅ Your order is ready! Come pick it up.");
                ivStatusIcon.setImageResource(R.drawable.ic_bell);
                break;
            case "COMPLETED":
                detailStatusText.setText("🎉 Order completed. Enjoy your meal!");
                ivStatusIcon.setImageResource(R.drawable.ic_star);
                tvEstimatedTime.setText("Thank you for ordering!");
                break;
            default:
                detailStatusText.setText("Status: " + status);
                break;
        }

        // ── Bill Summary ──
        tvDetailSubtotal.setText("₹" + String.format("%.2f", order.getSubtotal()));
        tvDetailTax.setText("₹" + String.format("%.2f", order.getTax()));
        tvDetailTotal.setText("₹" + String.format("%.2f", order.getTotalAmount()));

        // ── Progress Steps ──
        updateProgressSteps(status);
    }

    // ── PROGRESS STEP HIGHLIGHTING ─────────────────────────────────────────
    private void updateProgressSteps(String status) {

        int activeColor   = Color.parseColor("#E65C00"); // orange
        int inactiveColor = Color.parseColor("#AAAAAA"); // grey

        // Reset all to inactive
        stepPlaced.setTextColor(inactiveColor);
        stepPreparing.setTextColor(inactiveColor);
        stepReady.setTextColor(inactiveColor);
        stepCompleted.setTextColor(inactiveColor);

        line1.setBackgroundColor(inactiveColor);
        line2.setBackgroundColor(inactiveColor);
        line3.setBackgroundColor(inactiveColor);

        // Highlight steps based on current status
        // Each case falls through to highlight all previous steps too
        switch (status) {
            case "COMPLETED":
                stepCompleted.setTextColor(activeColor);
                line3.setBackgroundColor(activeColor);
                // fall through
            case "READY":
                stepReady.setTextColor(activeColor);
                line2.setBackgroundColor(activeColor);
                // fall through
            case "IN_PROGRESS":
                stepPreparing.setTextColor(activeColor);
                line1.setBackgroundColor(activeColor);
                // fall through
            case "PENDING":
                stepPlaced.setTextColor(activeColor);
                break;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (orderListener != null) orderListener.remove();
    }
}

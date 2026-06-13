package com.restaurant.foodorder;

/**
 * ══════════════════════════════════════════════════════════════════
 *  CUSTOMER-SIDE: Real-time Order Status Listener
 *  Add this code inside your customer's OrderStatusActivity.java
 *  (or wherever you show the order tracking screen)
 * ══════════════════════════════════════════════════════════════════
 *
 * Firestore fields read by customer app:
 *   "status"         → drives the step indicator / icon
 *   "statusMessage"  → the human-readable message shown to customer
 *   "estimatedTime"  → minutes remaining
 *   "queuePosition"  → their position in queue
 *
 * All of these are written by AdminDashboardActivity on every button tap,
 * so the customer's UI updates in < 1 second — no push notifications needed.
 */

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.*;

public class OrderStatusActivity extends AppCompatActivity {

    // ── Wire these TextViews to your layout ──────────────────────────────
    private TextView tvStatusLabel;       // e.g. "IN PROGRESS"
    private TextView tvStatusMessage;     // e.g. "Your order is being prepared..."
    private TextView tvWaitTime;          // e.g. "~10–15 min remaining"
    private TextView tvQueuePosition;     // e.g. "You are #3 in queue"
    private TextView tvPeopleAhead;       // e.g. "2 people ahead of you"

    private ListenerRegistration orderListener;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_status); // your layout

        db = FirebaseFirestore.getInstance();

        // Get the orderId passed from the previous screen
        String orderId = getIntent().getStringExtra("orderId");

        // Bind views (adjust IDs to match your layout)
        tvStatusLabel    = findViewById(R.id.tvOrderStatusLabel);
        tvStatusMessage  = findViewById(R.id.tvOrderStatusMessage);
        tvWaitTime       = findViewById(R.id.tvOrderWaitTime);
        tvQueuePosition  = findViewById(R.id.tvOrderQueuePosition);
        tvPeopleAhead    = findViewById(R.id.tvOrderPeopleAhead);

        // Start listening to real-time updates for this order
        listenToOrderStatus(orderId);
    }

    // ── REAL-TIME LISTENER ────────────────────────────────────────────────
    private void listenToOrderStatus(String orderId) {
        orderListener = db.collection("orders")
                .document(orderId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null || !snapshot.exists()) return;

                    // ── Read fields written by admin ──────────────────────
                    String status        = snapshot.getString("status");
                    String statusMessage = snapshot.getString("statusMessage");
                    Long   estimatedTime = snapshot.getLong("estimatedTime");
                    Long   queuePos      = snapshot.getLong("queuePosition");

                    // ── Update status label ───────────────────────────────
                    if (status != null) {
                        tvStatusLabel.setText(status.replace("_", " "));
                        applyStatusStyle(status);
                    }

                    // ── Update the main message (set by admin on each tap) ─
                    if (statusMessage != null) {
                        tvStatusMessage.setText(statusMessage);
                    }

                    // ── Wait time ─────────────────────────────────────────
                    if (estimatedTime != null) {
                        if (estimatedTime == 0) {
                            tvWaitTime.setText("");
                        } else {
                            tvWaitTime.setText("⏱ Approx. " + estimatedTime + " min remaining");
                        }
                    }

                    // ── Queue position & people ahead ─────────────────────
                    if (queuePos != null) {
                        tvQueuePosition.setText("You are #" + queuePos + " in the queue");
                        long ahead = queuePos - 1;
                        if (ahead <= 0) {
                            tvPeopleAhead.setText("🎉 You're next!");
                        } else {
                            tvPeopleAhead.setText("👥 " + ahead
                                    + (ahead == 1 ? " person" : " people") + " ahead of you");
                        }
                    }

                    // ── If COMPLETED hide the queue info ──────────────────
                    if ("COMPLETED".equals(status)) {
                        tvQueuePosition.setText("");
                        tvPeopleAhead.setText("");
                        tvWaitTime.setText("");
                    }
                });
    }

    // ── Colour / icon the status label based on status string ─────────────
    private void applyStatusStyle(String status) {
        int color;
        switch (status) {
            case "IN_PROGRESS": color = 0xFF2196F3; break; // blue
            case "READY":       color = 0xFF9C27B0; break; // purple
            case "COMPLETED":   color = 0xFF4CAF50; break; // green
            default:            color = 0xFFFF9800; break; // orange (PENDING)
        }
        tvStatusLabel.setTextColor(color);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (orderListener != null) orderListener.remove();
    }
}

/*
 ══════════════════════════════════════════════════════════════════
  SUMMARY: What the customer sees at each admin button tap
 ══════════════════════════════════════════════════════════════════

  Admin taps              Customer app shows
  ─────────────────────   ──────────────────────────────────────────────────
  "▶ Start Preparing"  →  "Your order is being prepared.
                           Ready in approximately 10–15 minutes!"
                           Status badge: IN PROGRESS (blue)

  "✅ Mark Ready"       →  "🎉 Your order is ready!
                           Please collect it from the counter."
                           Status badge: READY (purple)
                           Wait time: hidden

  "🏁 Complete"         →  "✅ Order completed.
                           Thank you for dining with us!"
                           Status badge: COMPLETED (green)
                           Order moves to history

  Queue recalculates    →  "Your order is in the queue.
  (PENDING orders)          Estimated wait: X min."
                           People ahead updates live
 ══════════════════════════════════════════════════════════════════
*/
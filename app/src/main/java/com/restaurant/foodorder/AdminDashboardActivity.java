package com.restaurant.foodorder;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.*;
import java.util.*;
import android.content.Intent;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvQueueCount, tvCurrentAvgTime;
    private EditText etAvgTime;
    private Button btnSaveAvgTime, btnClearQueue, btnNavAddFood, btnNavManageFood, btnNavProfile;// replace old line
    private RecyclerView rvAdminOrders;
    private TextView     tvNoOrders;
    private List<Order> orderList = new ArrayList<>();
    private AdminOrderAdapter orderAdapter;

    private FirebaseFirestore    db;
    private ListenerRegistration ordersReg;
    private long minutesPerOrder = 20;

    private static final int IN_PROGRESS_MIN = 10;
    private static final int IN_PROGRESS_MAX = 15;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db = FirebaseFirestore.getInstance();

        bindViews();
        setupOrdersRecycler();
        loadAvgTime();
        setupClickListeners();
        startOrdersListener();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Admin Dashboard");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void bindViews() {
        tvQueueCount     = findViewById(R.id.tvAdminQueueCount);
        tvCurrentAvgTime = findViewById(R.id.tvCurrentAvgTime);
        etAvgTime        = findViewById(R.id.etAvgTime);
        btnSaveAvgTime   = findViewById(R.id.btnSaveAvgTime);
        btnClearQueue    = findViewById(R.id.btnClearQueue);
        rvAdminOrders    = findViewById(R.id.rvAdminOrders);
        tvNoOrders       = findViewById(R.id.tvNoOrders);
        btnNavAddFood = findViewById(R.id.btnNavAddFood);// ADD this line
        btnNavManageFood = findViewById(R.id.btnNavManageFood);
        btnNavProfile = findViewById(R.id.btnNavProfile);
    }

    private void setupOrdersRecycler() {
        rvAdminOrders.setLayoutManager(new LinearLayoutManager(this));
        orderAdapter = new AdminOrderAdapter(orderList, this::updateOrderStatus);
        rvAdminOrders.setAdapter(orderAdapter);
    }

    private void startOrdersListener() {
        if (ordersReg != null) {
            ordersReg.remove();
            ordersReg = null;
        }

        ordersReg = db.collection("orders")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(this,
                                "Listener error: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (snapshots == null) return;

                    // Build fresh list of active orders
                    List<Order> activeOrders = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Order order = doc.toObject(Order.class);
                        if (order == null) continue;
                        order.setOrderId(doc.getId());

                        String s = order.getStatus();
                        if ("PENDING".equals(s)
                                || "IN_PROGRESS".equals(s)
                                || "READY".equals(s)) {
                            activeOrders.add(order);
                        }
                    }

                    // Refresh UI on main thread with a fresh list reference
                    runOnUiThread(() -> {
                        orderAdapter.updateOrders(activeOrders);

                        if (activeOrders.isEmpty()) {
                            tvNoOrders.setVisibility(View.VISIBLE);
                            rvAdminOrders.setVisibility(View.GONE);
                        } else {
                            tvNoOrders.setVisibility(View.GONE);
                            rvAdminOrders.setVisibility(View.VISIBLE);
                        }

                        int pendingCount = 0;
                        for (Order o : activeOrders) {
                            if ("PENDING".equals(o.getStatus())) pendingCount++;
                        }
                        tvQueueCount.setText(pendingCount + " orders waiting");
                    });
                });
    }

    private void updateOrderStatus(String orderId, String newStatus) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status",    newStatus);
        updates.put("updatedAt", new Date());

        switch (newStatus) {
            case "IN_PROGRESS":
                updates.put("statusMessage",
                        "Your order is being prepared. Ready in approximately "
                                + IN_PROGRESS_MIN + "–" + IN_PROGRESS_MAX + " minutes!");
                updates.put("estimatedTime", (long) IN_PROGRESS_MIN);
                break;
            case "READY":
                updates.put("statusMessage",
                        "🎉 Your order is ready! Please collect it from the counter.");
                updates.put("estimatedTime", 0L);
                break;
            case "COMPLETED":
                updates.put("statusMessage",
                        "✅ Order completed. Thank you for dining with us!");
                updates.put("estimatedTime", 0L);
                break;
        }

        db.collection("orders").document(orderId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this,
                            "Order → " + newStatus, Toast.LENGTH_SHORT).show();
                    if ("IN_PROGRESS".equals(newStatus)) {
                        recalculateWaitTimes();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Update failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    private void recalculateWaitTimes() {
        db.collection("orders")
                .whereEqualTo("status", "PENDING")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(snapshots -> {
                    WriteBatch batch = db.batch();
                    int position = 0;
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        long waitMins = position * minutesPerOrder;
                        batch.update(doc.getReference(), "estimatedTime",  waitMins);
                        batch.update(doc.getReference(), "queuePosition",  (long)(position + 1));
                        batch.update(doc.getReference(), "statusMessage",
                                "Your order is in the queue. Estimated wait: "
                                        + waitMins + " min.");
                        position++;
                    }
                    batch.commit();
                });
    }

    private void loadAvgTime() {
        db.collection("appConfig").document("queue")
                .get()
                .addOnSuccessListener(snap -> {
                    if (snap.exists()) {
                        Long avg = snap.getLong("avgPrepTimeMins");
                        if (avg != null) {
                            minutesPerOrder = avg;
                            tvCurrentAvgTime.setText("Current: " + avg + " min/order");
                            etAvgTime.setText(String.valueOf(avg));
                        }
                    }
                });
    }

    private void saveAvgTime() {
        String val = etAvgTime.getText().toString().trim();
        if (val.isEmpty()) {
            Toast.makeText(this, "Enter a value", Toast.LENGTH_SHORT).show();
            return;
        }
        minutesPerOrder = Long.parseLong(val);
        db.collection("appConfig").document("queue")
                .set(Collections.singletonMap("avgPrepTimeMins", minutesPerOrder))
                .addOnSuccessListener(unused -> {
                    tvCurrentAvgTime.setText("Current: " + minutesPerOrder + " min/order");
                    Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show();
                    recalculateWaitTimes();
                });
    }

    private void clearQueue() {
        db.collection("orders")
                .whereIn("status", Arrays.asList("PENDING", "IN_PROGRESS", "READY"))
                .get()
                .addOnSuccessListener(snap -> {
                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        batch.update(doc.getReference(), "status",        "COMPLETED");
                        batch.update(doc.getReference(), "statusMessage",
                                "✅ Order completed. Thank you for dining with us!");
                        batch.update(doc.getReference(), "estimatedTime", 0L);
                        batch.update(doc.getReference(), "updatedAt",     new Date());
                    }
                    batch.commit().addOnSuccessListener(unused ->
                            Toast.makeText(this,
                                    "All orders marked completed!",
                                    Toast.LENGTH_SHORT).show());
                });
    }

    private void setupClickListeners() {
        btnSaveAvgTime.setOnClickListener(v -> saveAvgTime());
        btnClearQueue.setOnClickListener(v -> clearQueue());

        if (btnNavAddFood != null)
            btnNavAddFood.setOnClickListener(v ->
                    startActivity(new Intent(this, AdminAddFoodActivity.class)));

        if (btnNavManageFood != null)
            btnNavManageFood.setOnClickListener(v ->
                    startActivity(new Intent(this, AdminManageFoodActivity.class)));

        if (btnNavProfile != null)
            btnNavProfile.setOnClickListener(v ->
                    startActivity(new Intent(this, AdminProfileActivity.class)));
    }

    @Override
    public boolean onSupportNavigateUp() {
        startActivity(new Intent(this, AdminProfileActivity.class));
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ordersReg != null) ordersReg.remove();
    }
}
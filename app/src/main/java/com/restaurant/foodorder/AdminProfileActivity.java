package com.restaurant.foodorder;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class AdminProfileActivity extends AppCompatActivity {

    private TextView tvTodayOrders, tvTodayRevenue;
    private TextView tvWeekOrders,  tvWeekRevenue;
    private TextView tvMonthOrders, tvMonthRevenue;
    private TextView tvTopItemsAllTime, tvTopItemsMonth;
    private RecyclerView rvWorkers;
    private Button btnAddWorker, btnProfileLogout;

    private FirebaseFirestore db;
    private List<Worker> workerList = new ArrayList<>();
    private AdminWorkerAdapter workerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);

        db = FirebaseFirestore.getInstance();

        bindViews();
        setupWorkerRecycler();
        loadStats();
        loadTopItems();
        loadWorkers();
        setupClickListeners();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Queue Eats — Admin");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void bindViews() {
        tvTodayOrders    = findViewById(R.id.tvTodayOrders);
        tvTodayRevenue   = findViewById(R.id.tvTodayRevenue);
        tvWeekOrders     = findViewById(R.id.tvWeekOrders);
        tvWeekRevenue    = findViewById(R.id.tvWeekRevenue);
        tvMonthOrders    = findViewById(R.id.tvMonthOrders);
        tvMonthRevenue   = findViewById(R.id.tvMonthRevenue);
        tvTopItemsAllTime= findViewById(R.id.tvTopItemsAllTime);
        tvTopItemsMonth  = findViewById(R.id.tvTopItemsMonth);
        rvWorkers        = findViewById(R.id.rvWorkers);
        btnAddWorker     = findViewById(R.id.btnAddWorker);
        btnProfileLogout = findViewById(R.id.btnProfileLogout);
    }

    private void setupWorkerRecycler() {
        rvWorkers.setLayoutManager(new LinearLayoutManager(this));
        workerAdapter = new AdminWorkerAdapter(workerList, db,
                (workerId, name) -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Remove Worker")
                            .setMessage("Remove " + name + "?")
                            .setPositiveButton("Remove", (d, w) ->
                                    db.collection("workerSchedule")
                                            .document(workerId)
                                            .delete()
                                            .addOnSuccessListener(u ->
                                                    Toast.makeText(this,
                                                            name + " removed",
                                                            Toast.LENGTH_SHORT).show()))
                            .setNegativeButton("Cancel", null)
                            .show();
                });
        rvWorkers.setAdapter(workerAdapter);
    }

    // ── STATS ────────────────────────────────────────────────────────────

    private void loadStats() {
        // Today
        Calendar todayStart = Calendar.getInstance();
        todayStart.set(Calendar.HOUR_OF_DAY, 0);
        todayStart.set(Calendar.MINUTE, 0);
        todayStart.set(Calendar.SECOND, 0);
        todayStart.set(Calendar.MILLISECOND, 0);

        // Week start (Monday)
        Calendar weekStart = Calendar.getInstance();
        weekStart.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        weekStart.set(Calendar.HOUR_OF_DAY, 0);
        weekStart.set(Calendar.MINUTE, 0);
        weekStart.set(Calendar.SECOND, 0);
        weekStart.set(Calendar.MILLISECOND, 0);

        // Month start
        Calendar monthStart = Calendar.getInstance();
        monthStart.set(Calendar.DAY_OF_MONTH, 1);
        monthStart.set(Calendar.HOUR_OF_DAY, 0);
        monthStart.set(Calendar.MINUTE, 0);
        monthStart.set(Calendar.SECOND, 0);
        monthStart.set(Calendar.MILLISECOND, 0);

        Date now = new Date();

        // Load all 3 ranges
        queryStats(todayStart.getTime(), now, "today");
        queryStats(weekStart.getTime(),  now, "week");
        queryStats(monthStart.getTime(), now, "month");
    }

    private void queryStats(Date from, Date to, String range) {
        db.collection("orders")
                .whereEqualTo("status", "COMPLETED")
                .whereGreaterThanOrEqualTo("createdAt", from)
                .whereLessThanOrEqualTo("createdAt", to)
                .get()
                .addOnSuccessListener(snapshots -> {
                    int    count   = snapshots.size();
                    double revenue = 0;
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Double amt = doc.getDouble("totalAmount");
                        if (amt != null) revenue += amt;
                    }

                    // Save to Firebase adminStats collection
                    Map<String, Object> stat = new HashMap<>();
                    stat.put("orders",    count);
                    stat.put("revenue",   revenue);
                    stat.put("updatedAt", new Date());
                    db.collection("adminStats").document(range).set(stat);

                    // Update UI
                    double finalRevenue = revenue;
                    int finalCount = count;
                    runOnUiThread(() -> {
                        switch (range) {
                            case "today":
                                tvTodayOrders.setText(String.valueOf(finalCount));
                                tvTodayRevenue.setText("₹" + String.format("%.0f", finalRevenue));
                                break;
                            case "week":
                                tvWeekOrders.setText(String.valueOf(finalCount));
                                tvWeekRevenue.setText("₹" + String.format("%.0f", finalRevenue));
                                break;
                            case "month":
                                tvMonthOrders.setText(String.valueOf(finalCount));
                                tvMonthRevenue.setText("₹" + String.format("%.0f", finalRevenue));
                                break;
                        }
                    });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Stats error: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    // ── TOP ITEMS ─────────────────────────────────────────────────────────

    private void loadTopItems() {
        // All time
        db.collection("orders")
                .whereEqualTo("status", "COMPLETED")
                .get()
                .addOnSuccessListener(snap -> {
                    Map<String, Integer> countMap = new HashMap<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        List<Map<String, Object>> items =
                                (List<Map<String, Object>>) doc.get("items");
                        if (items == null) continue;
                        for (Map<String, Object> item : items) {
                            String name = (String) item.get("name");
                            Object qtyObj = item.get("quantity");
                            int qty = qtyObj instanceof Long
                                    ? ((Long) qtyObj).intValue() : 1;
                            if (name != null)
                                countMap.put(name,
                                        countMap.getOrDefault(name, 0) + qty);
                        }
                    }
                    saveAndShowTopItems(countMap, "allTime", tvTopItemsAllTime);
                });

        // This month
        Calendar monthStart = Calendar.getInstance();
        monthStart.set(Calendar.DAY_OF_MONTH, 1);
        monthStart.set(Calendar.HOUR_OF_DAY, 0);
        monthStart.set(Calendar.MINUTE, 0);
        monthStart.set(Calendar.SECOND, 0);

        db.collection("orders")
                .whereEqualTo("status", "COMPLETED")
                .whereGreaterThanOrEqualTo("createdAt", monthStart.getTime())
                .get()
                .addOnSuccessListener(snap -> {
                    Map<String, Integer> countMap = new HashMap<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        List<Map<String, Object>> items =
                                (List<Map<String, Object>>) doc.get("items");
                        if (items == null) continue;
                        for (Map<String, Object> item : items) {
                            String name = (String) item.get("name");
                            Object qtyObj = item.get("quantity");
                            int qty = qtyObj instanceof Long
                                    ? ((Long) qtyObj).intValue() : 1;
                            if (name != null)
                                countMap.put(name,
                                        countMap.getOrDefault(name, 0) + qty);
                        }
                    }
                    saveAndShowTopItems(countMap, "thisMonth", tvTopItemsMonth);
                });
    }

    private void saveAndShowTopItems(Map<String, Integer> countMap,
                                     String docId,
                                     TextView tv) {
        // Sort by count descending
        List<Map.Entry<String, Integer>> sorted =
                new ArrayList<>(countMap.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());

        // Build display string + Firebase map
        StringBuilder sb = new StringBuilder();
        Map<String, Object> firebaseData = new HashMap<>();
        int rank = 1;
        for (Map.Entry<String, Integer> entry : sorted) {
            if (rank > 5) break;
            sb.append(rank).append(". ")
                    .append(entry.getKey())
                    .append("  ×").append(entry.getValue())
                    .append("\n");
            firebaseData.put(entry.getKey(), entry.getValue());
            rank++;
        }
        firebaseData.put("updatedAt", new Date());

        // Save to Firebase
        db.collection("topItems").document(docId).set(firebaseData);

        // Update UI
        String result = sb.toString().trim();
        runOnUiThread(() ->
                tv.setText(result.isEmpty() ? "No data yet" : result));
    }

    // ── WORKERS ───────────────────────────────────────────────────────────

    private void loadWorkers() {
        db.collection("workerSchedule")
                .orderBy("name", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    workerList.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Worker w = doc.toObject(Worker.class);
                        if (w != null) {
                            w.setWorkerId(doc.getId());
                            workerList.add(w);
                        }
                    }
                    runOnUiThread(() -> workerAdapter.notifyDataSetChanged());
                });
    }

    private void showAddWorkerDialog() {
        View view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_worker, null);

        EditText etName      = view.findViewById(R.id.etWorkerName);
        EditText etRole      = view.findViewById(R.id.etWorkerRole);
        EditText etPhone     = view.findViewById(R.id.etWorkerPhone);
        EditText etStartTime = view.findViewById(R.id.etWorkerStartTime);
        EditText etEndTime   = view.findViewById(R.id.etWorkerEndTime);
        Spinner  spShift     = view.findViewById(R.id.spWorkerShift);

        String[] shifts = {"Morning", "Evening", "Night"};
        spShift.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, shifts));

        new AlertDialog.Builder(this)
                .setTitle("Add Worker")
                .setView(view)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name  = etName.getText().toString().trim();
                    String role  = etRole.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String start = etStartTime.getText().toString().trim();
                    String end   = etEndTime.getText().toString().trim();
                    String shift = spShift.getSelectedItem().toString();

                    if (name.isEmpty() || role.isEmpty()) {
                        Toast.makeText(this,
                                "Name and Role are required",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Map<String, Object> worker = new HashMap<>();
                    worker.put("name",      name);
                    worker.put("role",      role);
                    worker.put("phone",     phone);
                    worker.put("startTime", start);
                    worker.put("endTime",   end);
                    worker.put("shift",     shift);
                    worker.put("active",    true);
                    worker.put("addedAt",   new Date());

                    db.collection("workerSchedule")
                            .add(worker)
                            .addOnSuccessListener(ref ->
                                    Toast.makeText(this,
                                            name + " added!",
                                            Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,
                                            "Failed: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupClickListeners() {
        btnAddWorker.setOnClickListener(v -> showAddWorkerDialog());
        btnProfileLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        startActivity(new Intent(this, AdminDashboardActivity.class));
        finish();
        return true;
    }
}
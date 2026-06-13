package com.restaurant.foodorder;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView   recyclerView;
    private View           emptyView;
    private List<Order>    orderList = new ArrayList<>();
    private OrderAdapter   adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        db           = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.rvOrders);
        emptyView    = findViewById(R.id.emptyView);

        // ✅ FIXED: OrderAdapter requires 2 params — list AND listener
        adapter = new OrderAdapter(orderList, order -> {
            android.content.Intent intent =
                    new android.content.Intent(this, OrderDetailActivity.class);
            intent.putExtra("orderId", order.getOrderId());
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadOrders();
    }

    private void loadOrders() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("orders")
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshots -> {
                    orderList.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Order o = doc.toObject(Order.class);
                        if (o != null) {
                            if (o.getOrderId() == null) o.setOrderId(doc.getId());
                            orderList.add(o);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    if (emptyView != null)
                        emptyView.setVisibility(orderList.isEmpty() ? View.VISIBLE : View.GONE);
                    recyclerView.setVisibility(orderList.isEmpty() ? View.GONE : View.VISIBLE);
                });
    }
}
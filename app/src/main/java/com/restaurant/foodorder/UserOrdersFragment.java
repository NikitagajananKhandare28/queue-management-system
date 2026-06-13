// ============================================================
// FILE: app/src/main/java/com/restaurant/foodorder/UserOrdersFragment.java
// PASTE: Replace entire content of UserOrdersFragment.java
// ============================================================
package com.restaurant.foodorder;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class UserOrdersFragment extends Fragment {

    private RecyclerView rvOrders;
    private OrderAdapter orderAdapter;
    private LinearLayout layoutEmpty, layoutLogin;
    private List<Order> orderList = new ArrayList<>();
    private ListenerRegistration listener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_user_orders, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvOrders     = view.findViewById(R.id.rvOrders);
        layoutEmpty  = view.findViewById(R.id.layoutEmpty);
        layoutLogin  = view.findViewById(R.id.layoutLogin);

        rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        orderAdapter = new OrderAdapter(orderList, order -> {
            Intent intent = new Intent(getActivity(), OrderDetailActivity.class);
            intent.putExtra("orderId", order.getOrderId());
            startActivity(intent);
        });
        rvOrders.setAdapter(orderAdapter);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            layoutLogin.setVisibility(View.VISIBLE);
            rvOrders.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.GONE);
            return;
        }
        loadOrders(user.getUid());
    }

    private void loadOrders(String uid) {
        listener = FirebaseFirestore.getInstance()
                .collection("orders")
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((qs, e) -> {
                    if (e != null || qs == null) return;
                    orderList.clear();
                    for (DocumentSnapshot doc : qs.getDocuments()) {
                        Order o = doc.toObject(Order.class);
                        if (o != null) orderList.add(o);
                    }
                    if (getActivity() == null) return;
                    getActivity().runOnUiThread(() -> {
                        orderAdapter.notifyDataSetChanged();
                        if (orderList.isEmpty()) {
                            layoutEmpty.setVisibility(View.VISIBLE);
                            rvOrders.setVisibility(View.GONE);
                        } else {
                            layoutEmpty.setVisibility(View.GONE);
                            rvOrders.setVisibility(View.VISIBLE);
                        }
                    });
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (listener != null) listener.remove();
    }
}
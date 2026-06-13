package com.restaurant.foodorder;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class CartFragment extends Fragment {

    private RecyclerView rvCart;
    private LinearLayout emptyView, checkoutBar;
    private TextView     tvSubtotal, tvDeliveryFee, tvTaxes, tvGrandTotal, tvItemCount;
    private CartAdapter  cartAdapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        // All IDs below exist in fragment_cart.xml
        rvCart        = view.findViewById(R.id.rvCart);
        emptyView     = view.findViewById(R.id.emptyView);
        checkoutBar   = view.findViewById(R.id.checkoutBar);
        tvSubtotal    = view.findViewById(R.id.tvSubtotal);
        tvTaxes       = view.findViewById(R.id.tvTaxes);       // ✅ exists in XML
        tvDeliveryFee = view.findViewById(R.id.tvDeliveryFee);
        tvGrandTotal  = view.findViewById(R.id.tvGrandTotal);
        tvItemCount   = view.findViewById(R.id.tvItemCount);

        cartAdapter = new CartAdapter(
                CartManager.getInstance().getCartItems(),
                this::refreshCart
        );

        rvCart.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCart.setAdapter(cartAdapter);

        view.findViewById(R.id.btnCheckout).setOnClickListener(v -> {
            if (CartManager.getInstance().isEmpty()) return;
            Intent intent = new Intent(getActivity(), CheckoutActivity.class);
            intent.putExtra("cartTotal", CartManager.getInstance().getTotal());
            startActivity(intent);
        });

        refreshCart();
        return view;
    }

    public void refreshCart() {
        if (cartAdapter != null) cartAdapter.notifyDataSetChanged();

        double sub      = CartManager.getInstance().getSubtotal();
        double tax      = CartManager.getInstance().getTax();
        double delivery = CartManager.getInstance().getDeliveryFee();
        double grand    = CartManager.getInstance().getTotal();
        int    count    = CartManager.getInstance().getItemCount();

        if (tvSubtotal    != null) tvSubtotal.setText("₹"    + String.format("%.0f", sub));
        if (tvTaxes       != null) tvTaxes.setText("₹"       + String.format("%.0f", tax));
        if (tvDeliveryFee != null) tvDeliveryFee.setText("₹" + String.format("%.0f", delivery));
        if (tvGrandTotal  != null) tvGrandTotal.setText("₹"  + String.format("%.0f", grand));
        if (tvItemCount   != null) tvItemCount.setText(count + (count == 1 ? " item" : " items"));

        boolean empty = CartManager.getInstance().isEmpty();
        if (rvCart      != null) rvCart.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (checkoutBar != null) checkoutBar.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (emptyView   != null) emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    @Override public void onResume() {
        super.onResume();
        refreshCart();
    }
}
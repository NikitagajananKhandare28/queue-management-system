package com.restaurant.foodorder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity implements PaymentResultListener {

    // ── RAZORPAY KEY ───────────────────────────────────────────────────────
    private static final String RAZORPAY_KEY = "rzp_test_SNcwozxo3HydZT";

    // ── Views ──────────────────────────────────────────────────────────────
    private TextView    tvSubtotal, tvTax, tvDeliveryFee, tvTotal;
    private TextView    tvItemsSummary;
    private CardView    cardOnline, cardCash;
    private ImageView   ivOnlineCheck, ivCashCheck;
    private Button      btnPlaceOrder;
    private ProgressBar progressBar;

    // ── State ──────────────────────────────────────────────────────────────
    private String selectedPayment = "ONLINE";
    private String currentOrderId  = null;
    private String userName        = "";
    private String userPhone       = "";
    private String userEmail       = "";

    // ── Firebase ───────────────────────────────────────────────────────────
    private FirebaseFirestore db;
    private FirebaseUser      currentUser;

    // ══════════════════════════════════════════════════════════════════════

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        db          = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        Checkout.preload(getApplicationContext());

        bindViews();
        loadUserDetails();
        displayOrderSummary();
        setupPaymentSelection();
        setupPlaceOrderButton();
    }

    // ══════════════════════════════════════════════════
    //  BIND VIEWS
    // ══════════════════════════════════════════════════
    private void bindViews() {
        tvSubtotal     = findViewById(R.id.tvCheckoutSubtotal);
        tvTax          = findViewById(R.id.tvCheckoutTax);
        tvDeliveryFee  = findViewById(R.id.tvCheckoutDeliveryFee);
        tvTotal        = findViewById(R.id.tvCheckoutTotal);
        tvItemsSummary = findViewById(R.id.tvCheckoutItemsSummary);
        cardOnline     = findViewById(R.id.cardPayOnline);
        cardCash       = findViewById(R.id.cardPayCash);
        ivOnlineCheck  = findViewById(R.id.ivOnlineCheck);
        ivCashCheck    = findViewById(R.id.ivCashCheck);
        btnPlaceOrder  = findViewById(R.id.btnPlaceOrder);
        progressBar    = findViewById(R.id.checkoutProgressBar);

        View back = findViewById(R.id.ivCheckoutBack);
        if (back != null) back.setOnClickListener(v -> finish());
    }

    // ══════════════════════════════════════════════════
    //  LOAD USER DETAILS
    // ══════════════════════════════════════════════════
    private void loadUserDetails() {
        if (currentUser == null) return;
        db.collection("users").document(currentUser.getUid())
                .get()
                .addOnSuccessListener(snap -> {
                    if (snap.exists()) {
                        userName  = snap.getString("name")  != null ? snap.getString("name")  : "";
                        userPhone = snap.getString("phone") != null ? snap.getString("phone") : "";
                        userEmail = snap.getString("email") != null ? snap.getString("email") : "";
                        if (userEmail.isEmpty() && currentUser.getEmail() != null) {
                            userEmail = currentUser.getEmail();
                        }
                    }
                });
    }

    // ══════════════════════════════════════════════════
    //  ORDER SUMMARY
    // ══════════════════════════════════════════════════
    private void displayOrderSummary() {
        CartManager cart = CartManager.getInstance();

        StringBuilder sb = new StringBuilder();
        for (FoodItem item : cart.getCartItems()) {
            sb.append(item.getQuantity()).append("× ").append(item.getName()).append("\n");
        }
        tvItemsSummary.setText(sb.toString().trim());

        tvSubtotal.setText("₹"    + String.format("%.0f", cart.getSubtotal()));
        tvTax.setText("₹"         + String.format("%.0f", cart.getTax()));
        tvDeliveryFee.setText("₹" + String.format("%.0f", cart.getDeliveryFee()));
        tvTotal.setText("₹"       + String.format("%.0f", cart.getTotal()));
    }

    // ══════════════════════════════════════════════════
    //  PAYMENT SELECTION
    // ══════════════════════════════════════════════════
    private void setupPaymentSelection() {
        selectOnline();
        cardOnline.setOnClickListener(v -> selectOnline());
        cardCash.setOnClickListener(v -> selectCash());
    }

    private void selectOnline() {
        selectedPayment = "ONLINE";
        cardOnline.setCardBackgroundColor(getResources().getColor(R.color.primary_orange));
        cardCash.setCardBackgroundColor(getResources().getColor(android.R.color.white));
        ivOnlineCheck.setVisibility(View.VISIBLE);
        ivCashCheck.setVisibility(View.GONE);
        btnPlaceOrder.setText("PAY NOW  ₹" + String.format("%.0f", CartManager.getInstance().getTotal()));
    }

    private void selectCash() {
        selectedPayment = "CASH_ON_COUNTER";
        cardCash.setCardBackgroundColor(getResources().getColor(R.color.primary_orange));
        cardOnline.setCardBackgroundColor(getResources().getColor(android.R.color.white));
        ivCashCheck.setVisibility(View.VISIBLE);
        ivOnlineCheck.setVisibility(View.GONE);
        btnPlaceOrder.setText("PLACE ORDER (Cash on Counter)");
    }

    // ══════════════════════════════════════════════════
    //  PLACE ORDER BUTTON
    // ══════════════════════════════════════════════════
    private void setupPlaceOrderButton() {
        btnPlaceOrder.setOnClickListener(v -> {
            if (CartManager.getInstance().isEmpty()) {
                Toast.makeText(this, "Your cart is empty!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedPayment.equals("ONLINE")) {
                startOnlinePayment();
            } else {
                placeCashOrder();
            }
        });
    }

    // ══════════════════════════════════════════════════
    //  RAZORPAY ONLINE PAYMENT
    // ══════════════════════════════════════════════════
    private void startOnlinePayment() {
        showLoading(true);
        try {
            Checkout checkout = new Checkout();
            checkout.setKeyID(RAZORPAY_KEY);
            checkout.setImage(R.mipmap.ic_launcher);

            JSONObject options = new JSONObject();
            options.put("name",        "Restaurant Order");
            options.put("description", "Food Order Payment");
            options.put("currency",    "INR");

            int amountInPaise = (int)(CartManager.getInstance().getTotal() * 100);
            options.put("amount", amountInPaise);

            // Pre-fill user details
            JSONObject prefill = new JSONObject();
            prefill.put("name",    userName);
            prefill.put("email",   userEmail);
            prefill.put("contact", userPhone);
            options.put("prefill", prefill);

            // Theme
            JSONObject theme = new JSONObject();
            theme.put("color", "#FF6B00");
            options.put("theme", theme);

            checkout.open(this, options);
            showLoading(false);

        } catch (Exception e) {
            showLoading(false);
            Toast.makeText(this, "Payment error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    // ══════════════════════════════════════════════════
    //  RAZORPAY CALLBACKS
    // ══════════════════════════════════════════════════
    @Override
    public void onPaymentSuccess(String razorpayPaymentId) {
        saveOrderToFirestore("ONLINE", "PAID", razorpayPaymentId);
    }

    @Override
    public void onPaymentError(int code, String response) {
        String msg;
        switch (code) {
            case Checkout.NETWORK_ERROR:
                msg = "Network error. Please check your internet connection.";
                break;
            case Checkout.INVALID_OPTIONS:
                msg = "Invalid payment options. Contact support.";
                break;
            default:
                msg = "Payment cancelled or failed. Try again.";
                break;
        }
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        showLoading(false);
    }

    // ══════════════════════════════════════════════════
    //  CASH ON COUNTER
    // ══════════════════════════════════════════════════
    private void placeCashOrder() {
        showLoading(true);
        saveOrderToFirestore("CASH_ON_COUNTER", "PENDING", null);
    }

    // ══════════════════════════════════════════════════
    //  SAVE ORDER TO FIRESTORE
    // ══════════════════════════════════════════════════
    private void saveOrderToFirestore(String paymentMethod,
                                      String paymentStatus,
                                      String razorpayPayId) {
        showLoading(true);

        CartManager cart = CartManager.getInstance();
        String uid = currentUser != null ? currentUser.getUid() : "guest";

        Map<String, Object> orderData = new HashMap<>();
        orderData.put("userId",            uid);
        orderData.put("userName",          userName);
        orderData.put("userPhone",         userPhone);
        orderData.put("items",             cart.getCartItemsAsMap());
        orderData.put("subtotal",          cart.getSubtotal());
        orderData.put("tax",               cart.getTax());
        orderData.put("deliveryFee",       cart.getDeliveryFee());
        orderData.put("totalAmount",       cart.getTotal());
        orderData.put("status",            "PENDING");
        orderData.put("paymentMethod",     paymentMethod);
        orderData.put("paymentStatus",     paymentStatus);
        orderData.put("razorpayPaymentId", razorpayPayId != null ? razorpayPayId : "");
        orderData.put("createdAt",         com.google.firebase.firestore.FieldValue.serverTimestamp());

        db.collection("orders")
                .add(orderData)
                .addOnSuccessListener(docRef -> {
                    currentOrderId = docRef.getId();
                    docRef.update("orderId", currentOrderId);
                    cart.clear();
                    showLoading(false);
                    goToConfirmation(currentOrderId, paymentMethod, paymentStatus);
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this,
                            "Failed to place order: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // ══════════════════════════════════════════════════
    //  NAVIGATE TO CONFIRMATION
    // ══════════════════════════════════════════════════
    private void goToConfirmation(String orderId,
                                  String paymentMethod,
                                  String paymentStatus) {
        Intent intent = new Intent(this, OrderConfirmationActivity.class);
        intent.putExtra("orderId",       orderId);
        intent.putExtra("paymentMethod", paymentMethod);
        intent.putExtra("paymentStatus", paymentStatus);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    // ══════════════════════════════════════════════════
    //  UTILS
    // ══════════════════════════════════════════════════
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnPlaceOrder.setEnabled(!show);
    }
}
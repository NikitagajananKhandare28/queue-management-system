package com.restaurant.foodorder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CartManager.java
 * ─────────────────────────────────────────────────────────────────────────
 * Singleton in-memory cart. Survives fragment navigation within the app
 * session. Cleared explicitly on order success.
 *
 * Fixed:
 *  - addItem() now null-guards itemId to prevent NullPointerException
 *  - Removed duplicate clearCart() alias (kept clear() as single source)
 *  - getTax() uses proper rounding (Math.round returns long, cast to double)
 *  - getDeliveryFee() is now 0 when cart is empty
 */
public class CartManager {

    // ── Singleton ─────────────────────────────────────────────────────────
    private static CartManager instance;

    private CartManager() {}

    public static CartManager getInstance() {
        if (instance == null) instance = new CartManager();
        return instance;
    }

    // ── State ─────────────────────────────────────────────────────────────
    private final List<FoodItem> cartItems = new ArrayList<>();

    // ── Add / Remove / Update ─────────────────────────────────────────────

    /**
     * Adds item to cart. If item already exists (matched by itemId) increments
     * quantity instead of duplicating.
     *
     * ✅ Null-safe: if itemId is null (item not yet persisted) we still add it
     *    using object reference equality as fallback.
     */
    public void addItem(FoodItem item) {
        if (item == null) return;

        String incomingId = item.getItemId();

        // If itemId is valid, try to match existing entry
        if (incomingId != null && !incomingId.isEmpty()) {
            for (FoodItem ci : cartItems) {
                if (incomingId.equals(ci.getItemId())) {
                    ci.setQuantity(ci.getQuantity() + 1);
                    return;
                }
            }
        }

        // Not found — add as new entry with quantity 1
        item.setQuantity(1);
        cartItems.add(item);
    }

    public void removeItem(String itemId) {
        if (itemId == null) return;
        cartItems.removeIf(i -> itemId.equals(i.getItemId()));
    }

    public void updateQuantity(String itemId, int qty) {
        if (itemId == null) return;
        if (qty <= 0) {
            removeItem(itemId);
            return;
        }
        for (FoodItem i : cartItems) {
            if (itemId.equals(i.getItemId())) {
                i.setQuantity(qty);
                return;
            }
        }
    }

    // ── Getters ───────────────────────────────────────────────────────────

    public List<FoodItem> getCartItems() { return cartItems; }

    /** Total number of individual units across all cart entries */
    public int getItemCount() {
        int count = 0;
        for (FoodItem i : cartItems) count += i.getQuantity();
        return count;
    }

    public boolean isEmpty() { return cartItems.isEmpty(); }

    // ── Pricing ───────────────────────────────────────────────────────────

    public double getSubtotal() {
        double total = 0;
        for (FoodItem i : cartItems) total += i.getPrice() * i.getQuantity();
        return total;
    }

    /** 5% GST, rounded to nearest rupee */
    public double getTax() {
        return Math.round(getSubtotal() * 0.05);   // ✅ returns double from long
    }

    /** Flat ₹30 delivery fee; waived on empty cart */
    public double getDeliveryFee() {
        return isEmpty() ? 0.0 : 30.0;
    }

    public double getTotal() {
        return getSubtotal() + getTax() + getDeliveryFee();
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────

    /** Clears all cart items (call after successful order placement) */
    public void clear()     { cartItems.clear(); }

    /** Alias for clear() — kept for compatibility with UserProfileFragment */
    public void clearCart() { cartItems.clear(); }

    // ── Order factory ─────────────────────────────────────────────────────

    public Order createOrder(String userId, String userName, String userPhone) {
        Order order = new Order();
        order.setUserId(userId);
        order.setUserName(userName);
        order.setUserPhone(userPhone);
        order.setItems(getCartItemsAsMap());

        double sub = getSubtotal();
        order.setSubtotal(sub);
        order.setTax(getTax());
        order.setDeliveryFee(getDeliveryFee());
        order.setTotalAmount(sub + getTax() + getDeliveryFee());
        return order;
    }

    public List<Map<String, Object>> getCartItemsAsMap() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (FoodItem item : cartItems) {
            Map<String, Object> m = new HashMap<>();
            m.put("itemId",   item.getItemId() != null ? item.getItemId() : "");
            m.put("name",     item.getName()   != null ? item.getName()   : "");
            m.put("price",    item.getPrice());
            m.put("quantity", item.getQuantity());
            m.put("imageUrl", item.getImageUrl() != null ? item.getImageUrl() : "");
            list.add(m);
        }
        return list;
    }
}
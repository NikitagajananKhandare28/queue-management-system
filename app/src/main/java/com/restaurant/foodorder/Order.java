package com.restaurant.foodorder;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Order.java
 * Firestore document model for a placed order.
 */
public class Order {

    // ── Fields ────────────────────────────────────────────────────────────
    private String              orderId;
    private String              userId;
    private String              userName;
    private String              userPhone;
    private List<Map<String, Object>> items;
    private double              subtotal;
    private double              tax;
    private double              deliveryFee;
    private double              totalAmount;
    private String              status;        // PENDING / CONFIRMED / PREPARING / READY / COMPLETED
    private String              paymentMethod; // "ONLINE" or "CASH_ON_COUNTER"
    private String              paymentStatus; // "PAID" / "PENDING" / "FAILED"
    private String              razorpayOrderId;
    private String              razorpayPaymentId;
    private int estimatedTime;
    private int queuePosition;
    private String orderStatus;
    private int queueNumber;
    private String statusMessage;

    @ServerTimestamp
    private Date                createdAt;

    public Order() {} // Required for Firestore

    // ── Getters & Setters ─────────────────────────────────────────────────
    public String getOrderId()                        { return orderId; }
    public void   setOrderId(String v)                { orderId = v; }

    public String getUserId()                         { return userId; }
    public void   setUserId(String v)                 { userId = v; }

    public String getUserName()                       { return userName; }
    public void   setUserName(String v)               { userName = v; }

    public String getUserPhone()                      { return userPhone; }
    public void   setUserPhone(String v)              { userPhone = v; }

    public List<Map<String, Object>> getItems()       { return items; }
    public void   setItems(List<Map<String, Object>> v){ items = v; }

    public double getSubtotal()                       { return subtotal; }
    public void   setSubtotal(double v)               { subtotal = v; }

    public double getTax()                            { return tax; }
    public void   setTax(double v)                    { tax = v; }

    public double getDeliveryFee()                    { return deliveryFee; }
    public void   setDeliveryFee(double v)            { deliveryFee = v; }

    public double getTotalAmount()                    { return totalAmount; }
    public void   setTotalAmount(double v)            { totalAmount = v; }

    public String getStatus()                         { return status; }
    public void   setStatus(String v)                 { status = v; }

    public String getPaymentMethod()                  { return paymentMethod; }
    public void   setPaymentMethod(String v)          { paymentMethod = v; }

    public String getPaymentStatus()                  { return paymentStatus; }
    public void   setPaymentStatus(String v)          { paymentStatus = v; }

    public String getRazorpayOrderId()                { return razorpayOrderId; }
    public void   setRazorpayOrderId(String v)        { razorpayOrderId = v; }

    public String getRazorpayPaymentId()              { return razorpayPaymentId; }
    public void   setRazorpayPaymentId(String v)      { razorpayPaymentId = v; }

    public Date   getCreatedAt()                      { return createdAt; }
    public void   setCreatedAt(Date v)                { createdAt = v; }
    public int getEstimatedTime() {
        return estimatedTime;
    }

    public int getQueuePosition() {
        return queuePosition;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public int getQueueNumber() {
        return queueNumber;
    }
    public void setEstimatedTime(int v) { estimatedTime = v; }
    public void setQueuePosition(int v)  { queuePosition = v; }
    public void setQueueNumber(int v)    { queueNumber = v; }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

}
package com.restaurant.foodorder;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseHelper {

    private static FirebaseHelper instance;
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    // Private constructor
    private FirebaseHelper() {
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
    }

    // Singleton getInstance
    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    // ========== AUTH METHODS ==========

    public FirebaseAuth getAuth() {
        return auth;
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }
    public boolean isUserLoggedIn() {
        return auth.getCurrentUser() != null;
    }
    public void signOut() {
        auth.signOut();
    }

    // ========== FIRESTORE METHODS ==========

    public FirebaseFirestore getFirestore() {
        return firestore;
    }

    // Users collection
    public CollectionReference getUsersCollection() {
        return firestore.collection("users");
    }

    public DocumentReference getUserDocument(String userId) {
        return firestore.collection("users").document(userId);
    }

    // Food items collection
    public CollectionReference getFoodItemsCollection() {
        return firestore.collection("foodItems");
    }

    public DocumentReference getFoodItemDocument(String itemId) {
        return firestore.collection("foodItems").document(itemId);
    }

    // Orders collection
    public CollectionReference getOrdersCollection() {
        return firestore.collection("orders");
    }

    public DocumentReference getOrderDocument(String orderId) {
        return firestore.collection("orders").document(orderId);
    }

    // Generate order ID
    public String generateOrderId() {
        return firestore.collection("orders").document().getId();
    }
}
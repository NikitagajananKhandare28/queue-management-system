package com.restaurant.foodorder;

import com.google.firebase.firestore.Exclude;
import java.util.HashMap;
import java.util.Map;

public class User {
    private String userId;
    private String name;
    private String email;
    private String phone;
    private String role; // "customer" or "admin"
    private String profileImageUrl;
    private boolean emailVerified;
    private boolean phoneVerified;
    private String fcmToken;
    private long createdAt;
    private long lastLogin;

    public User() {
        // Default constructor required for Firestore
    }

    public User(String userId, String name, String email, String phone, String role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.emailVerified = false;
        this.phoneVerified = false;
        this.createdAt = System.currentTimeMillis();
        this.lastLogin = System.currentTimeMillis();
    }

    // Getters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public String getProfileImageUrl() { return profileImageUrl; }
    public boolean isEmailVerified() { return emailVerified; }
    public boolean isPhoneVerified() { return phoneVerified; }
    public String getFcmToken() { return fcmToken; }
    public long getCreatedAt() { return createdAt; }
    public long getLastLogin() { return lastLogin; }

    // Setters
    public void setUserId(String userId) { this.userId = userId; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setRole(String role) { this.role = role; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }
    public void setPhoneVerified(boolean phoneVerified) { this.phoneVerified = phoneVerified; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public void setLastLogin(long lastLogin) { this.lastLogin = lastLogin; }

    @Exclude
    public boolean isAdmin() {
        return "admin".equals(role);
    }

    @Exclude
    public boolean isCustomer() {
        return "customer".equals(role);
    }

    @Exclude
    public boolean isFullyVerified() {
        return emailVerified && phoneVerified;
    }

    @Exclude
    public Map<String, Object> toMap() {
        HashMap<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("name", name);
        result.put("email", email);
        result.put("phone", phone);
        result.put("role", role);
        result.put("profileImageUrl", profileImageUrl);
        result.put("emailVerified", emailVerified);
        result.put("phoneVerified", phoneVerified);
        result.put("fcmToken", fcmToken);
        result.put("createdAt", createdAt);
        result.put("lastLogin", lastLogin);
        return result;
    }
}
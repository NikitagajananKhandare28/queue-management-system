package com.restaurant.foodorder;

import com.google.firebase.firestore.PropertyName;

/**
 * FoodItem.java
 * ─────────────────────────────────────────────────────────────────────────
 * CRITICAL FIX: Firestore serializes boolean fields named "isX" ambiguously.
 * When Firestore sees { "isVeg": true } it maps to the Java field, but the
 * auto-generated getter isVeg() causes the Firestore SDK to look for field
 * name "veg" (stripping "is"). We fix this with @PropertyName to force the
 * exact Firestore field name on both getter and setter.
 *
 * This fixes:
 *  - isVeg: true  → was showing "Non-Veg" ❌  → now shows "Veg" ✅
 *  - isAvailable: true → was showing "Not Available" ❌ → now shows "Available" ✅
 */
public class FoodItem {

    private String  itemId;
    private String  name;
    private String  description;
    private String  category;
    private String  imageUrl;
    private double  price;
    private float   rating;
    private int     ratingCount;
    private boolean isVeg;
    private boolean isAvailable;
    private boolean bestseller;
    private int     prepTimeMinutes;
    private int     quantity; // local only, not stored in Firestore

    public FoodItem() {} // Required for Firestore

    // ── itemId ────────────────────────────────────────────────────────────
    public String getItemId()            { return itemId; }
    public void   setItemId(String v)    { itemId = v; }

    // ── name ──────────────────────────────────────────────────────────────
    public String getName()              { return name; }
    public void   setName(String v)      { name = v; }

    // ── description ───────────────────────────────────────────────────────
    public String getDescription()       { return description; }
    public void   setDescription(String v){ description = v; }

    // ── category ──────────────────────────────────────────────────────────
    public String getCategory()          { return category; }
    public void   setCategory(String v)  { category = v; }

    // ── imageUrl ──────────────────────────────────────────────────────────
    public String getImageUrl()          { return imageUrl; }
    public void   setImageUrl(String v)  { imageUrl = v; }

    // ── price ─────────────────────────────────────────────────────────────
    public double getPrice()             { return price; }
    public void   setPrice(double v)     { price = v; }

    // ── rating ────────────────────────────────────────────────────────────
    public float  getRating()            { return rating; }
    public void   setRating(float v)     { rating = v; }

    // ── ratingCount ───────────────────────────────────────────────────────
    public int    getRatingCount()       { return ratingCount; }
    public void   setRatingCount(int v)  { ratingCount = v; }

    // ── isVeg ─────────────────────────────────────────────────────────────
    // @PropertyName forces Firestore to use "isVeg" (not "veg") for both read & write
    @PropertyName("isVeg")
    public boolean isVeg()               { return isVeg; }

    @PropertyName("isVeg")
    public void    setVeg(boolean v)     { isVeg = v; }

    // ── isAvailable ───────────────────────────────────────────────────────
    // @PropertyName forces Firestore to use "isAvailable" (not "available")
    @PropertyName("isAvailable")
    public boolean isAvailable()         { return isAvailable; }

    @PropertyName("isAvailable")
    public void    setAvailable(boolean v){ isAvailable = v; }

    // ── bestseller ────────────────────────────────────────────────────────
    public boolean isBestseller()        { return bestseller; }
    public void    setBestseller(boolean v){ bestseller = v; }

    // ── prepTimeMinutes ───────────────────────────────────────────────────
    public int    getPrepTimeMinutes()          { return prepTimeMinutes; }
    public void   setPrepTimeMinutes(int v)     { prepTimeMinutes = v; }

    // ── quantity (local cart use only) ────────────────────────────────────
    public int    getQuantity()          { return quantity; }
    public void   setQuantity(int v)     { quantity = v; }

    // ── helpers ───────────────────────────────────────────────────────────

    /** Returns "₹180" — no decimal places for whole numbers */
    public String getFormattedPrice() {
        return "₹" + String.format("%.0f", price);
    }

    /** Alias used in ItemDetailActivity */
    public int getReviewCount() {
        return ratingCount;
    }
}
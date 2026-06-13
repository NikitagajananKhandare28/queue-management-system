package com.restaurant.foodorder;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

/**
 * AdminAddFoodActivity.java  — NEW FILE
 * Layout: res/layout/activity_admin_add_food.xml  (provided separately)
 * Register in AndroidManifest.xml:
 *   <activity android:name=".AdminAddFoodActivity" android:exported="false"/>
 */
public class AdminAddFoodActivity extends AppCompatActivity {

    private EditText etName, etDesc, etPrice, etImageUrl, etCategory, etRating;
    private Switch switchAvailable, switchBestseller;
    private Button btnSave;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_food);

        db = FirebaseFirestore.getInstance();

        etName          = findViewById(R.id.etAdminFoodName);
        etDesc          = findViewById(R.id.etAdminFoodDesc);
        etPrice         = findViewById(R.id.etAdminFoodPrice);
        etImageUrl      = findViewById(R.id.etAdminFoodImageUrl);
        etCategory      = findViewById(R.id.etAdminFoodCategory);
        etRating        = findViewById(R.id.etAdminFoodRating);
        switchAvailable = findViewById(R.id.switchAdminAddAvailable);
        switchBestseller= findViewById(R.id.switchAdminAddBestseller);
        btnSave         = findViewById(R.id.btnAdminSaveFood);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Add Food Item");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        btnSave.setOnClickListener(v -> saveFood());
    }

    private void saveFood() {
        String name     = etName.getText().toString().trim();
        String desc     = etDesc.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String ratingStr= etRating.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Name and Price are required", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> food = new HashMap<>();
        food.put("name",        name);
        food.put("description", desc);
        food.put("price",       Double.parseDouble(priceStr));
        food.put("imageUrl",    imageUrl);
        food.put("category",    category);
        food.put("rating",      ratingStr.isEmpty() ? 4.0 : Double.parseDouble(ratingStr));
        food.put("reviewCount", 0);
        food.put("available",   switchAvailable.isChecked());
        food.put("bestseller",  switchBestseller.isChecked());
        food.put("isVeg",       false); // default — add a switch if needed

        db.collection("foodItems")
                .add(food)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, name + " added!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
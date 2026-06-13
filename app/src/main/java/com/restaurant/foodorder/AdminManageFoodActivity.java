package com.restaurant.foodorder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.*;
import java.util.ArrayList;
import java.util.List;

public class AdminManageFoodActivity extends AppCompatActivity {

    private RecyclerView rvFoodList;
    private TextView tvNoFood;
    private FloatingActionButton fabAddFood;

    private List<FoodItem> foodList = new ArrayList<>();
    private AdminFoodAdapter foodAdapter;
    private FirebaseFirestore db;
    private ListenerRegistration foodReg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_food);

        db = FirebaseFirestore.getInstance();

        rvFoodList  = findViewById(R.id.rvAdminFoodList);
        tvNoFood    = findViewById(R.id.tvAdminNoFood);
        fabAddFood  = findViewById(R.id.fabAdminAddFood);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Manage Food Items");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvFoodList.setLayoutManager(new LinearLayoutManager(this));
        foodAdapter = new AdminFoodAdapter(foodList, db);
        rvFoodList.setAdapter(foodAdapter);

        fabAddFood.setOnClickListener(v ->
                startActivity(new Intent(this, AdminAddFoodActivity.class)));

        startFoodListener();
    }

    private void startFoodListener() {
        foodReg = db.collection("foodItems")
                .orderBy("name", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(this,
                                "Error: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (snapshots == null) return;

                    List<FoodItem> fresh = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        FoodItem item = doc.toObject(FoodItem.class);
                        if (item != null) {
                            item.setItemId(doc.getId());
                            fresh.add(item);
                        }
                    }

                    runOnUiThread(() -> {
                        foodList.clear();
                        foodList.addAll(fresh);
                        foodAdapter.notifyDataSetChanged();

                        tvNoFood.setVisibility(
                                foodList.isEmpty() ? View.VISIBLE : View.GONE);
                        rvFoodList.setVisibility(
                                foodList.isEmpty() ? View.GONE : View.VISIBLE);
                    });
                });
    }


    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (foodReg != null) foodReg.remove();
    }
}
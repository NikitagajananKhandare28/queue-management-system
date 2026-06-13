package com.restaurant.foodorder;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.restaurant.foodorder.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loadFragment(new HomeFragment());

        binding.bottomNav.setOnItemSelectedListener(item -> {

            Fragment fragment;

            int id = item.getItemId();

            if (id == R.id.nav_home)
                fragment = new HomeFragment();

            else if (id == R.id.nav_orders)
                fragment = new UserOrdersFragment();

            else if (id == R.id.nav_cart)
                fragment = new CartFragment();

            else
                fragment = new UserProfileFragment();

            return loadFragment(fragment);
        });
    }
    public void navigateTo(int menuItemId) {
        binding.bottomNav.setSelectedItemId(menuItemId);
    }
    private boolean loadFragment(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();

        return true;
    }
}
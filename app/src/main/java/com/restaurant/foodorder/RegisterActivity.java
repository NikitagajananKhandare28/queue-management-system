package com.restaurant.foodorder;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;


public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout nameLayout, emailLayout, phoneLayout, passwordLayout;
    private EditText nameEditText, emailEditText, phoneEditText, passwordEditText;
    private RadioGroup userTypeRadioGroup;
    private RadioButton customerRadio, adminRadio;
    private Button registerButton;
    private TextView loginTextView;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;

    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initializeViews();
        setupListeners();
        firebaseHelper = FirebaseHelper.getInstance();
        mAuth = FirebaseAuth.getInstance();

    }

    private void initializeViews() {
        nameLayout = findViewById(R.id.nameLayout);
        emailLayout = findViewById(R.id.emailLayout);
        phoneLayout = findViewById(R.id.phoneLayout);
        passwordLayout = findViewById(R.id.passwordLayout);

        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        passwordEditText = findViewById(R.id.passwordEditText);

        userTypeRadioGroup = findViewById(R.id.userTypeRadioGroup);
        customerRadio = findViewById(R.id.customerRadio);
        adminRadio = findViewById(R.id.adminRadio);

        registerButton = findViewById(R.id.registerButton);
        loginTextView = findViewById(R.id.loginTextView);
        progressBar = findViewById(R.id.progressBar);

        customerRadio.setChecked(true);
    }

    private void setupListeners() {
        registerButton.setOnClickListener(v -> {
            if (validateInputs()) {
                performRegistration();
            }
        });

        loginTextView.setOnClickListener(v -> {
            finish();
        });
    }

    private boolean validateInputs() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        nameLayout.setError(null);
        emailLayout.setError(null);
        phoneLayout.setError(null);
        passwordLayout.setError(null);

        if (TextUtils.isEmpty(name)) {
            nameLayout.setError("Name is required");
            nameEditText.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(email)) {
            emailLayout.setError("Email is required");
            emailEditText.requestFocus();
            return false;
        }

        if (!Utils.isValidEmail(email)) {
            emailLayout.setError("Invalid email format");
            emailEditText.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(phone)) {
            phoneLayout.setError("Phone is required");
            phoneEditText.requestFocus();
            return false;
        }

        if (!Utils.isValidPhone(phone)) {
            phoneLayout.setError("Invalid phone number");
            phoneEditText.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            passwordLayout.setError("Password is required");
            passwordEditText.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            passwordLayout.setError("Password must be at least 6 characters");
            passwordEditText.requestFocus();
            return false;
        }

        return true;
    }

    private void performRegistration() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String role  = customerRadio.isChecked() ? "customer" : "admin";

        showProgress(true);
        Utils.hideKeyboard(this);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = firebaseHelper.getCurrentUser();
                        if (firebaseUser != null) {
                            User user = new User(firebaseUser.getUid(), name, email, phone, role);
                            user.setEmailVerified(true); // For demo, set as verified
                            user.setPhoneVerified(true); // For demo, set as verified
                            saveUserToDatabase(user);
                        }
                    } else {
                        showProgress(false);
                        String errorMessage = "Registration failed";
                        if (task.getException() != null) {
                            errorMessage = task.getException().getMessage();
                        }
                        Utils.showLongToast(this, errorMessage);
                    }
                });
    }

    private void saveUserToDatabase(User user) {
        // Step 1: Save to Firestore
        firebaseHelper.getUserDocument(user.getUserId())
                .set(user)
                .addOnSuccessListener(aVoid -> {

                    // Step 2: Also save to Realtime Database
                    com.google.firebase.database.FirebaseDatabase.getInstance()
                            .getReference("Users")
                            .child(user.getUserId())
                            .setValue(user.toMap(), (error, ref) -> {
                                if (error == null) {
                                    showProgress(false);
                                    Utils.showToast(this, "Registration successful!");

                                    Intent intent;
                                    if (user.isAdmin()) {
                                        intent = new Intent(RegisterActivity.this, AdminDashboardActivity.class);
                                    } else {
                                        intent = new Intent(RegisterActivity.this, MainActivity.class);
                                    }
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    showProgress(false);
                                    Utils.showLongToast(this, "Error saving user: " + error.getMessage());
                                }
                            });
                })
                .addOnFailureListener(e -> {
                    showProgress(false);
                    Utils.showLongToast(this, "Error: " + e.getMessage());
                });
    }

    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        registerButton.setEnabled(!show);
    }
}
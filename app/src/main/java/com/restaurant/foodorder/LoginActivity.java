package com.restaurant.foodorder;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.FirebaseApp;
import android.util.Log;
import com.restaurant.foodorder.User;
import com.restaurant.foodorder.FoodItem;



import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.restaurant.foodorder.R;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout emailLayout, passwordLayout;
    private EditText emailEditText, passwordEditText;
    private Button loginButton;
    private TextView registerTextView, forgotPasswordTextView;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;


    private FirebaseHelper firebaseHelper;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initializeViews();
        setupListeners();
        firebaseHelper = FirebaseHelper.getInstance();
        mAuth = FirebaseAuth.getInstance();
        Log.d("FIREBASE_TEST", "Firebase app: " + FirebaseApp.getApps(this).size());


    }

    private void initializeViews() {
        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerTextView = findViewById(R.id.registerTextView);
        forgotPasswordTextView = findViewById(R.id.forgotPasswordTextView);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        loginButton.setOnClickListener(v -> {
            if (validateInputs()) {
                performLogin();
            }
        });

        registerTextView.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        forgotPasswordTextView.setOnClickListener(v -> {
            showForgotPasswordDialog();
        });
    }

    private boolean validateInputs() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        emailLayout.setError(null);
        passwordLayout.setError(null);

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

        if (TextUtils.isEmpty(password)) {
            passwordLayout.setError("Password is required");
            passwordEditText.requestFocus();
            return false;
        }

        return true;
    }

    private void performLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        showProgress(true);
        Utils.hideKeyboard(this);

        firebaseHelper.getAuth().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    showProgress(false);

                    if (task.isSuccessful()) {
                        Utils.showToast(this, "Login successful!");

                        // ✅ Get UID directly from task result — more reliable
                        String uid = task.getResult().getUser().getUid();

                        Log.d("LOGIN_DEBUG", "UID: " + uid); // verify in Logcat

                        if (uid == null) {
                            Utils.showLongToast(this, "Login error: UID is null");
                            return;
                        }

                        firebaseHelper.getUserDocument(uid).get()
                                .addOnSuccessListener(documentSnapshot -> {
                                    showProgress(false);
                                    User user = documentSnapshot.toObject(User.class);

                                    Intent intent;
                                    if (user != null && user.isAdmin()) {
                                        intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                                    } else {
                                        intent = new Intent(LoginActivity.this, MainActivity.class);
                                    }
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    showProgress(false);
                                    Log.e("LOGIN_ERROR", "Firestore fetch failed: " + e.getMessage()); // 👈 ADD
                                    Utils.showLongToast(LoginActivity.this, "Error fetching user data: " + e.getMessage());
                                });
                    }
                    else
    {
                        String errorMessage = "Login failed. Please check your credentials.";
                        if (task.getException() != null) {
                            errorMessage = task.getException().getMessage();
                        }
                        Utils.showLongToast(this, errorMessage);
                    }
                });
    }

    private void showForgotPasswordDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Reset Password");
        builder.setMessage("Enter your email address:");

        final EditText input = new EditText(this);
        input.setHint("Email");
        input.setPadding(50, 30, 50, 30);
        builder.setView(input);

        builder.setPositiveButton("Send", (dialog, which) -> {
            String email = input.getText().toString().trim();
            if (!Utils.isValidEmail(email)) {
                Utils.showToast(this, "Please enter a valid email");
                return;
            }

            showProgress(true);
            firebaseHelper.getAuth().sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        showProgress(false);
                        if (task.isSuccessful()) {
                            Utils.showLongToast(this, "Password reset email sent!");
                        } else {
                            Utils.showLongToast(this, "Failed to send reset email");
                        }
                    });
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!show);
        emailEditText.setEnabled(!show);
        passwordEditText.setEnabled(!show);
    }
}
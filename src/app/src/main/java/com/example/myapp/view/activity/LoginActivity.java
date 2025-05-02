package com.example.myapp.view.activity;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.myapp.R;
import com.example.myapp.repository.DataRepository;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";

    private EditText editTextEmail;
    private EditText editTextPassword;
    private Button buttonLogin;

    // Firebase Firestore instance
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);

        // Initialize Firebase Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        editTextEmail = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);

        // Set click listener for login button
        buttonLogin.setOnClickListener(v -> {
            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            // Validate input
            if (TextUtils.isEmpty(email)) {
                editTextEmail.setError("Email cannot be empty");
                return;
            }

            if (TextUtils.isEmpty(password)) {
                editTextPassword.setError("Password cannot be empty");
                return;
            }

            // Validate user with Firebase
            validateUserWithFirebase(email, password);
        });
    }

    /**
     * Validates user credentials using Firebase Firestore
     * @param email The user's email
     * @param password The user's password
     */
    private void validateUserWithFirebase(String email, String password) {
        Log.d(TAG, "Validating user: " + email);

        // Query based on email
        db.collection("accounts")
                .whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Log result size for debugging
                        Log.d(TAG, "Query result count: " + task.getResult().size());

                        if (task.getResult().isEmpty()) {
                            // No matching email found
                            Toast.makeText(LoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        boolean userFound = false;

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Log.d(TAG, "Found document: " + document.getId());

                            // Retrieve password field
                            String storedPassword = document.getString("password");

                            // Check if password matches
                            if (storedPassword != null && storedPassword.equals(password)) {
                                userFound = true;
                                Log.d(TAG, "Password matched!");

                                // Retrieve username
                                String name = document.getString("name");

                                // Handle successful login
                                handleSuccessfulLogin(name, isAdmin(name));
                                break;
                            }
                        }

                        if (!userFound) {
                            // Email found but password does not match
                            Toast.makeText(LoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        // Query failed
                        Log.e(TAG, "User query failed", task.getException());
                        Toast.makeText(LoginActivity.this, "Login failed: " +
                                        (task.getException() != null ? task.getException().getMessage() : "Unknown error"),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /**
     * Handles operations after successful login
     * @param username The username
     * @param isAdmin Whether the user is an admin
     */
    private void handleSuccessfulLogin(String username, boolean isAdmin) {
        // Display success message
        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();

        // Initialize data
        DataRepository.getInstance().initData(LoginActivity.this);

        // Navigate to appropriate dashboard based on user type
        if (isAdmin) {
            // Admin user navigates to admin dashboard
            startActivity(new Intent(LoginActivity.this, AdminDashboardActivity.class));
        } else {
            // Regular user navigates to user dashboard
            startActivity(new Intent(LoginActivity.this, UserDashboardActivity.class));
        }
    }

    /**
     * Checks if the user is an admin
     * @param username The username
     * @return True if the user is an admin, false otherwise
     */
    private boolean isAdmin(String username) {
        return username != null && username.toLowerCase().contains("user001");
    }
}
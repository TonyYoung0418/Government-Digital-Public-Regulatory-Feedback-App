package com.example.myapp.view.activity;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.myapp.R;
import com.example.myapp.service.AuthService;
import com.example.myapp.service.AuthService.LoginCallback;

/**
 * Activity for handling user login via email and password.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Binding UI components for email, password, and login button</li>
 *   <li>Validating input fields for non-empty values</li>
 *   <li>Performing asynchronous authentication via AuthService</li>
 *   <li>Storing authenticated user info in SharedPreferences</li>
 *   <li>Navigating to the appropriate dashboard based on user role</li>
 * </ul>
 *
 * @author Chengxu Yang u7954427
 */
public class LoginActivity extends AppCompatActivity {
    // Input field for user email
    private EditText editTextEmail;
    // Input field for user password
    private EditText editTextPassword;
    // Button to trigger login attempt
    private Button buttonLogin;

    // Singleton service for authentication
    private AuthService authService;

    // SharedPreferences keys for persisting user data
    private static final String PREFS_NAME    = "UserPrefs";
    private static final String KEY_USER_ID   = "user_id";
    private static final String KEY_IS_ADMIN  = "is_admin";
    private static final String KEY_USER_NAME = "user_name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inflate the login screen layout
        setContentView(R.layout.login_activity);

        // Bind UI components by their IDs
        editTextEmail    = findViewById(R.id.editTextUsername);  // field holds email
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin      = findViewById(R.id.buttonLogin);

        // Obtain the AuthService singleton instance
        authService = AuthService.getInstance();

        // Set click listener to initiate login when button is pressed
        buttonLogin.setOnClickListener(v -> attemptLogin());
    }

    /**
     * Validates input fields and initiates asynchronous login.
     */
    private void attemptLogin() {
        String email    = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // Ensure email is provided
        if (TextUtils.isEmpty(email)) {
            editTextEmail.setError("Email cannot be empty");
            return;
        }
        // Ensure password is provided
        if (TextUtils.isEmpty(password)) {
            editTextPassword.setError("Password cannot be empty");
            return;
        }

        // Disable login button to prevent repeated clicks
        buttonLogin.setEnabled(false);

        // Perform async authentication
        authService.login(email, password, new LoginCallback() {
            @Override
            public void onComplete(boolean success, boolean isAdmin, int userId, String userName) {
                runOnUiThread(() -> {
                    // Re-enable login button
                    buttonLogin.setEnabled(true);
                    if (success) {
                        // Persist user info and navigate on success
                        saveUserInfo(userId, isAdmin, userName);
                        onLoginSuccess(isAdmin, userId);
                    } else {
                        // Show error on failure
                        onLoginFailed();
                    }
                });
            }
        });
    }

    /**
     * Stores authenticated user information in SharedPreferences.
     */
    private void saveUserInfo(int userId, boolean isAdmin, String userName) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_USER_ID, userId);
        editor.putBoolean(KEY_IS_ADMIN, isAdmin);
        editor.putString(KEY_USER_NAME, userName);
        editor.apply();
    }

    /**
     * Handles successful login: shows a toast and navigates to admin or user dashboard.
     *
     * @param isAdmin whether the user has administrative privileges
     * @param userId  the authenticated user's ID
     */
    private void onLoginSuccess(boolean isAdmin, int userId) {
        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();

        // Choose dashboard based on role
        Intent intent = isAdmin
                ? new Intent(this, AdminDashboardActivity.class)
                : new Intent(this, UserDashboardActivity.class);
        intent.putExtra("USER_ID", userId);

        startActivity(intent);
        finish();
    }

    /**
     * Displays an error toast when authentication fails.
     */
    private void onLoginFailed() {
        Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
    }
}

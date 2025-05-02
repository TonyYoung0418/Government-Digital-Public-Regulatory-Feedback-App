package com.example.myapp.view.activity;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.myapp.R;
import com.example.myapp.service.AuthService;
import com.example.myapp.service.AuthService.LoginCallback;
import com.example.myapp.repository.DataRepository;

/**
 * Activity for handling user login via email and password.
 * Uses AuthService to authenticate asynchronously and navigates
 * to the appropriate dashboard based on user role, passing the userId forward.
 */
public class LoginActivity extends AppCompatActivity {
    private EditText editTextEmail;
    private EditText editTextPassword;
    private Button buttonLogin;

    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);

        // Initialize UI components
        editTextEmail    = findViewById(R.id.editTextUsername);  // actually holds email
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin      = findViewById(R.id.buttonLogin);

        // Obtain singleton AuthService
        authService = AuthService.getInstance();

        // Set click listener for login button
        buttonLogin.setOnClickListener(v -> attemptLogin());
    }

    /**
     * Validates input and initiates asynchronous login.
     */
    private void attemptLogin() {
        String email    = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // Validate email
        if (TextUtils.isEmpty(email)) {
            editTextEmail.setError("Email cannot be empty");
            return;
        }
        // Validate password
        if (TextUtils.isEmpty(password)) {
            editTextPassword.setError("Password cannot be empty");
            return;
        }

        // Disable login button to prevent multiple clicks
        buttonLogin.setEnabled(false);

        // Perform asynchronous login via AuthService
        authService.login(email, password, new LoginCallback() {
            @Override
            public void onComplete(boolean success, boolean isAdmin, int userId, String userName) {
                runOnUiThread(() -> {
                    buttonLogin.setEnabled(true);
                    if (success) {
                        onLoginSuccess(isAdmin, userId);
                    } else {
                        onLoginFailed();
                    }
                });
            }
        });
    }

    /**
     * Called when login succeeds. Initializes data and starts the proper dashboard,
     * passing the userId through the Intent.
     *
     * @param isAdmin whether the authenticated user has admin privileges
     * @param userId  the ID of the authenticated user
     */
    private void onLoginSuccess(boolean isAdmin, int userId) {
        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();

        // Initialize application data (e.g., load feedback stream)
        DataRepository.getInstance().initData(this);

        // Prepare Intent and pass userId as extra
        Intent intent = isAdmin
                ? new Intent(this, AdminDashboardActivity.class)
                : new Intent(this, UserDashboardActivity.class);
        intent.putExtra("USER_ID", userId);

        startActivity(intent);
        finish();
    }

    /**
     * Called when login fails. Shows an error message.
     */
    private void onLoginFailed() {
        Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
    }
}

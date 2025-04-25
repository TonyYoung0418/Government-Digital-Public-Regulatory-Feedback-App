package com.example.myapp.view;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.example.myapp.R;  // Imports the automatically generated R resource class
import com.example.myapp.data.UserRepository;
import com.example.myapp.model.DataRepository;

public class LoginActivity extends AppCompatActivity {
    private EditText editTextUsername;
    private EditText editTextPassword;
    private Button buttonLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);

        // Initialize UI components
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);

        // Set click listener for login button
        buttonLogin.setOnClickListener(v -> {
            String username = editTextUsername.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            // Validate user credentials
            boolean ok = UserRepository.getInstance()
                    .validateUser(LoginActivity.this,
                            username, password);

            if (ok) {
                // Show success message
                Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
                // Initialize data
                DataRepository.getInstance().initData(LoginActivity.this);

                // Check user type and navigate to appropriate screen
                if (isAdmin(username)) {
                    // Admin user navigates to admin interface
                    startActivity(new Intent(LoginActivity.this, DataViewActivity.class));
                } else {
                    // Regular user navigates to user dashboard
                    startActivity(new Intent(LoginActivity.this, UserDashboardActivity.class));
                }

                // Optional: Close login page to prevent returning via back button
                // finish();
            } else {
                // Show error message for incorrect credentials
                Toast.makeText(this, "Username or password incorrect", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Checks if the user is an admin
     * @param username The username to check
     * @return True if the user is an admin, false otherwise
     */
    private boolean isAdmin(String username) {
        // Implementation to determine user type
        // Example: Admin usernames contain "admin"
        return username.toLowerCase().contains("admin");

        // Alternative: If UserRepository provides role information
        // return UserRepository.getInstance().getUserRole(username).equals("admin");
    }
}
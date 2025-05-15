/**
 * Activity for editing a user's profile information.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Toolbar setup with up-navigation</li>
 *   <li>Loading existing user data into input fields via UserService</li>
 *   <li>Validating and collecting user inputs for name, email, password, phone, and introduction</li>
 *   <li>Submitting updates through UserService with success and failure callbacks</li>
 *   <li>Logging key actions for testing and debugging</li>
 * </ul>
 *
 * @author Yixiao Zhao u8022117
 */
package com.example.myapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.myapp.R;
import com.example.myapp.model.UserData;
import com.example.myapp.service.UserService;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

public class EditProfileActivity extends AppCompatActivity {
    // Input fields for profile attributes
    private EditText editName, editEmail, editPassword, editPhone, editIntro;
    // Button to save changes
    private Button   btnSave;
    // Tag for logging
    private static final String TAG = "EditProfile";
    // Service for user data operations
    private UserService userService;
    // ID of the user being edited
    private int userId;
    // Current privacy setting to preserve
    private boolean currentPrivacy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inflate the layout for editing profile
        setContentView(R.layout.activity_edit_profile);

        // Set up toolbar with back arrow and title
        Toolbar toolbar = findViewById(R.id.toolbar_edit);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Edit Profile");

        // Handle up-navigation: log action and finish activity
        toolbar.setNavigationOnClickListener(v -> {
            Log.d(TAG, "Up navigation clicked, finishing Activity");
            finish();
        });

        // Bind UI components by their IDs
        editName     = findViewById(R.id.editName);
        editEmail    = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        editPhone    = findViewById(R.id.editPhone);
        editIntro    = findViewById(R.id.editIntro);
        btnSave      = findViewById(R.id.btnSave);

        // Initialize UserService singleton
        userService = UserService.getInstance(this);
        // Retrieve user ID from Intent extras
        userId      = getIntent().getIntExtra("user_id", -1);

        // Load existing user data asynchronously
        userService.findUserById(
                userId,
                new OnSuccessListener<UserData>() {
                    @Override
                    public void onSuccess(UserData user) {
                        // Populate input fields with loaded data
                        editName.setText(user.getName());
                        editEmail.setText(user.getEmail());
                        editPassword.setText(user.getPassword());
                        editPhone.setText(String.valueOf(user.getPhoneNum()));
                        editIntro.setText(user.getIntroduction());
                        // Preserve current privacy setting
                        currentPrivacy = user.isProfileIsPrivate();
                    }
                },
                new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Log and show error toast if loading fails
                        Log.d(TAG, "Load failed: " + e.getMessage());
                        Toast.makeText(
                                EditProfileActivity.this,
                                "Load failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        // Handle Save button clicks to update user profile
        btnSave.setOnClickListener(v -> {
            // Read and trim input values
            String name     = editName.getText().toString().trim();
            String email    = editEmail.getText().toString().trim();
            String pwd      = editPassword.getText().toString().trim();
            String phoneStr = editPhone.getText().toString().trim();
            long   phone    = 0L;
            try {
                // Parse phone number
                phone = Long.parseLong(phoneStr);
            } catch (NumberFormatException ignored) {
                // Keep default 0L if parsing fails
            }

            String intro = editIntro.getText().toString().trim();

            // Create updated UserData object
            UserData updated = new UserData(
                    userId, name, email, pwd,
                    phone, intro, currentPrivacy
            );

            // Submit update request asynchronously
            userService.updateUser(
                    updated,
                    aVoid -> {
                        // On success: log and show confirmation toast, then finish
                        Log.d(TAG, "Profile updated successfully");
                        Toast.makeText(
                                EditProfileActivity.this,
                                "Profile updated",
                                Toast.LENGTH_SHORT
                        ).show();
                        finish();
                    },
                    e -> {
                        // On failure: show error toast and log message
                        Toast.makeText(
                                EditProfileActivity.this,
                                "Update failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        Log.d(TAG, "Update failed: " + e.getMessage());
                    }
            );
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Handle system up-navigation by finishing activity
        finish();
        return true;
    }
}

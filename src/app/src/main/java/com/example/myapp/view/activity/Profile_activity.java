package com.example.myapp.view.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.MenuItem;

import com.example.myapp.R;
import com.example.myapp.model.UserData;
import com.example.myapp.service.UserService;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

/**
 * Activity for displaying and managing the current user's profile.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Edge-to-edge layout and window inset padding</li>
 *   <li>Toolbar setup with back/up navigation</li>
 *   <li>Asynchronous loading of user profile data via UserService</li>
 *   <li>Populating UI fields (name, ID, email, phone, introduction, avatar)</li>
 *   <li>Privacy toggle to switch between public and private profile settings</li>
 *   <li>Navigation to EditProfileActivity for editing profile details</li>
 *   <li>Refreshing the profile view when returning to this activity</li>
 * </ul>
 *
 * @author Yixiao Zhao u8022117
 */
public class Profile_activity extends AppCompatActivity {
    private TextView nameView;
    private TextView idView;
    private TextView emailView;
    private TextView phoneView;
    private TextView introView;
    private ImageView profilePicture;
    private static final String TAG = "Profile_activity";

    // Array of possible profile images
    private final int[] profileImages = {
            R.drawable.prof1, R.drawable.prof2, R.drawable.prof3,
            R.drawable.prof4, R.drawable.prof5, R.drawable.prof6
    };

    private ToggleButton toggle;
    private Button btnEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable content under system bars
        EdgeToEdge.enable(this);
        setContentView(R.layout.profile_activity);

        // Initialize the UserService and retrieve current user ID
        UserService userService = UserService.getInstance(this);
        int currentUserId = getCurrentUserId();

        // Bind UI components
        nameView       = findViewById(R.id.profileName);
        idView         = findViewById(R.id.profileUserId);
        emailView      = findViewById(R.id.profileEmail);
        phoneView      = findViewById(R.id.profilePhone);
        introView      = findViewById(R.id.profileIntro);
        toggle         = findViewById(R.id.privacyToggle);
        profilePicture = findViewById(R.id.profilePicture);

        // Toolbar setup with up-navigation
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        getSupportActionBar().setTitle("My Profile");

        // Apply padding for status & navigation bars on the toolbar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, v.getPaddingBottom());
            return insets;
        });

        // Load and display user profile data
        userService.findUserById(
                currentUserId,
                new OnSuccessListener<UserData>() {
                    @Override
                    public void onSuccess(UserData user) {
                        // Populate profile fields
                        nameView.setText(user.getName());
                        idView.setText("User ID: " + user.getId());
                        emailView.setText("Email: " + user.getEmail());
                        phoneView.setText("Phone: " + user.getPhoneNum());
                        introView.setText(user.getIntroduction());
                        // Set privacy toggle initial state (checked = public)
                        toggle.setChecked(!user.isProfileIsPrivate());
                    }
                },
                new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle load failure
                        Log.d(TAG, "Failed to load profile: " + e.getMessage());
                        Toast.makeText(
                                Profile_activity.this,
                                "Failed to load profile: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        // Handle toggle changes to update privacy setting
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Determine new privacy value based on toggle state
            boolean setPrivate = !isChecked;
            Log.d(TAG, isChecked ? "Profile set to Public" : "Profile set to Private");
            Toast.makeText(
                    Profile_activity.this,
                    isChecked ? "Profile set to Public" : "Profile set to Private",
                    Toast.LENGTH_SHORT
            ).show();

            // Update privacy setting on the server
            userService.setUserPrivacy(
                    currentUserId,
                    setPrivate,
                    aVoid -> {
                        Log.d(TAG, "Privacy updated");
                        Toast.makeText(this, "Privacy updated", Toast.LENGTH_SHORT).show();
                    },
                    error -> {
                        Log.d(TAG, "Update failed: " + error.getMessage());
                        Toast.makeText(this, "Update failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
            );
        });

        // Navigate to EditProfileActivity when Edit button is clicked
        btnEdit = findViewById(R.id.btnEditProfile);
        btnEdit.setOnClickListener(v -> {
            Intent it = new Intent(this, EditProfileActivity.class);
            it.putExtra("user_id", currentUserId);
            startActivity(it);
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle toolbar up-navigation
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Retrieve the current user ID from SharedPreferences.
     */
    private int getCurrentUserId() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        return prefs.getInt("user_id", -1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload profile data when returning to this activity
        loadUserProfile();
    }

    /**
     * Reloads the user profile fields with the latest data.
     */
    void loadUserProfile() {
        UserService userService = UserService.getInstance(this);
        int currentUserId = getCurrentUserId();
        userService.findUserById(
                currentUserId,
                user -> {
                    // Update UI fields on success
                    nameView.setText(user.getName());
                    idView.setText("User ID: " + user.getId());
                    emailView.setText(user.getEmail());
                    phoneView.setText(String.valueOf(user.getPhoneNum()));
                    introView.setText(user.getIntroduction());
                    toggle.setChecked(!user.isProfileIsPrivate());
                },
                error -> {
                    // Handle load failure
                    Log.d(TAG, "Failed to load profile: " + error.getMessage());
                    Toast.makeText(
                            this,
                            "Failed to load profile: " + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                }
        );
    }
}

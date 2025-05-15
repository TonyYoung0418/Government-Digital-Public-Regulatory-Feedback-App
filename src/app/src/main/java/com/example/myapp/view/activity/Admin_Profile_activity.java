package com.example.myapp.view.activity;

import static java.lang.Thread.sleep;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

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
 * Activity for displaying an administrator's user profile.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Edge-to-edge layout to extend content under system bars</li>
 *   <li>Toolbar initialization with up-navigation</li>
 *   <li>Intent parsing for TEST_MODE flag, user ID, and optional profile image</li>
 *   <li>Asynchronous loading of user data via UserService with success/failure callbacks</li>
 *   <li>Binding of user fields (name, ID, email, phone, introduction) to UI views</li>
 *   <li>Error handling through logs and Toast messages</li>
 *   <li>Navigation actions logged for Espresso verification</li>
 * </ul>
 *
 * @author Yixiao Zhao u8022117
 */
public class Admin_Profile_activity extends AppCompatActivity {
    // UI references for profile fields
    private TextView nameView, idView, emailView, phoneView, introView;
    private ImageView profilePicture;

    // ID of the user to load
    private int currentUserId;

    // Tag for logging
    private static final String TAG = "AdminProfile";

    // Service for fetching user data
    private UserService userService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Enable edge-to-edge drawing under status/navigation bars
        EdgeToEdge.enable(this);
        // Inflate the layout for this activity
        setContentView(R.layout.admin_profile_activity);

        // Obtain singleton instance of UserService
        userService = UserService.getInstance(this);

        // Parse TEST_MODE flag (not used here) and user_id extra
        boolean testMode = getIntent().getBooleanExtra("TEST_MODE", false);
        currentUserId = getIntent().getIntExtra("user_id", -1);
        // Validate user ID
        if (currentUserId == -1) {
            Log.d(TAG, "Invalid user ID");
            Toast.makeText(this, "Invalid user ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Bind UI components by ID
        nameView = findViewById(R.id.profileName);
        idView = findViewById(R.id.profileUserId);
        emailView = findViewById(R.id.profileEmail);
        phoneView = findViewById(R.id.profilePhone);
        introView = findViewById(R.id.profileIntro);
        profilePicture = findViewById(R.id.profilePicture); // optional placeholder

        // Load profile image resource from Intent or use default placeholder
        int imageResId = getIntent().getIntExtra(
                "profileImageId",
                R.drawable.ic_profile_placeholder
        );
        profilePicture.setImageResource(imageResId);

        // Set up the app bar (Toolbar) with home/up button enabled
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        // Adjust toolbar padding to accommodate system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, v.getPaddingBottom());
            return insets;
        });

        // Asynchronously load user data and update UI on success
        userService.findUserById(
                currentUserId,
                new OnSuccessListener<UserData>() {
                    @Override
                    public void onSuccess(UserData user) {
                        // Populate UI fields with returned user data
                        nameView.setText(user.getName());
                        idView.setText("User ID: " + user.getId());
                        emailView.setText("Email: " + user.getEmail());
                        phoneView.setText("Phone: " + user.getPhoneNum());
                        introView.setText(user.getIntroduction());
                        // Update toolbar title to user's name
                        getSupportActionBar().setTitle(user.getName() + "'s Profile");
                    }
                },
                new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Log error and notify user, then close activity
                        Log.d(TAG, "Failed to load profile: " + e.getMessage());
                        Toast.makeText(
                                Admin_Profile_activity.this,
                                "Failed to load profile: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        finish();
                    }
                }
        );

        // Handle navigation (up) button clicks in the toolbar
        toolbar.setNavigationOnClickListener(v -> {
            Log.d(TAG, "Navigate up clicked, finishing Activity");
            finish();
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle system home/up button presses
        if (item.getItemId() == android.R.id.home) {
            Log.d(TAG, "Navigate up clicked, finishing Activity");
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

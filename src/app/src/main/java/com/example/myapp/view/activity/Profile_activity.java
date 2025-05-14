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

public class Profile_activity extends AppCompatActivity {
    private TextView nameView;
    private TextView idView;
    private TextView emailView;
    private TextView phoneView;
    private TextView introView;
    private ImageView profilePicture;
    private static final String TAG = "Profile_activity";

    private final int[] profileImages = {
            R.drawable.prof1, R.drawable.prof2, R.drawable.prof3,
            R.drawable.prof4, R.drawable.prof5, R.drawable.prof6
    };

    private ToggleButton toggle;
    private Button btnEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.profile_activity);

        UserService userService = UserService.getInstance(this);
        int currentUserId = getCurrentUserId();

        nameView       = findViewById(R.id.profileName);
        idView         = findViewById(R.id.profileUserId);
        emailView      = findViewById(R.id.profileEmail);
        phoneView      = findViewById(R.id.profilePhone);
        introView      = findViewById(R.id.profileIntro);
        toggle         = findViewById(R.id.privacyToggle);
        profilePicture = findViewById(R.id.profilePicture);

        // Initialize toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        getSupportActionBar().setTitle("My Profile");

        EdgeToEdge.enable(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, v.getPaddingBottom());
            return insets;
        });

        userService.findUserById(
                currentUserId,
                new OnSuccessListener<UserData>() {
                    @Override
                    public void onSuccess(UserData user) {
                        // populate UI
                        nameView.setText(user.getName());
                        idView.setText("User ID: " + user.getId());
                        emailView.setText("Email: " + user.getEmail());
                        phoneView.setText("Phone: " + user.getPhoneNum());
                        introView.setText(user.getIntroduction());

                        // set toggle initial state (private = OFF means public)
                        toggle.setChecked(!user.isProfileIsPrivate());
                    }
                },
                new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.d(TAG, "Failed to load profile: " + e.getMessage());
                        Toast.makeText(
                                Profile_activity.this,
                                "Failed to load profile: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        // Find the ToggleButton
        ToggleButton toggle = findViewById(R.id.privacyToggle);

        // Handle toggle events
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Profile is public
                Log.d(TAG, "Profile set to Public");
                Toast.makeText(Profile_activity.this, "Profile set to Public", Toast.LENGTH_SHORT).show();
                userService.setUserPrivacy(
                        currentUserId,
                        false,  // or false
                        aVoid -> {
                            // runs on success
                            Log.d(TAG, "Privacy updated");
                            Toast.makeText(this, "Privacy updated", Toast.LENGTH_SHORT).show();
                        },
                        e -> {
                            // runs on failure
                            Log.d(TAG, "Update failed: " + e.getMessage());
                            Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                );
            } else {
                // Profile is private
                Log.d(TAG, "Profile set to Private");
                Toast.makeText(Profile_activity.this, "Profile set to Private", Toast.LENGTH_SHORT).show();
                userService.setUserPrivacy(
                        currentUserId,
                        true,  // or false
                        aVoid -> {
                            // runs on success
                            Log.d(TAG, "Privacy updated");
                            Toast.makeText(this, "Privacy updated", Toast.LENGTH_SHORT).show();
                        },
                        e -> {
                            // runs on failure
                            Log.d(TAG, "Update failed: " + e.getMessage());
                            Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                );
            }
        });

        btnEdit = findViewById(R.id.btnEditProfile);
        btnEdit.setOnClickListener(v -> {
            Intent it = new Intent(this, EditProfileActivity.class);
            it.putExtra("user_id", currentUserId);
            startActivity(it);
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            //Animation? To be assigned...
//            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private int getCurrentUserId() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        return prefs.getInt("user_id", -1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserProfile();
    }

    void loadUserProfile() {
        UserService userService = UserService.getInstance(this);
        int currentUserId = getCurrentUserId();
        userService.findUserById(
                currentUserId,
                user -> {
                    nameView.setText(user.getName());
                    idView.setText("User ID: " + user.getId());
                    emailView.setText(user.getEmail());
                    phoneView.setText(String.valueOf(user.getPhoneNum()));
                    introView.setText(user.getIntroduction());
                    toggle.setChecked(!user.isProfileIsPrivate());
                },
                error -> {
                    Toast.makeText(
                            this, "Failed to load profile: " + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                    Log.d(TAG, "Failed to load profile: " + error.getMessage());
                }
        );
    }
}

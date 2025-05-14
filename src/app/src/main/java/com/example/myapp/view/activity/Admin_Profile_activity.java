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

public class Admin_Profile_activity extends AppCompatActivity {
    private TextView nameView, idView, emailView, phoneView, introView;
    private ImageView profilePicture;
    private int currentUserId;
    private static final String TAG = "AdminProfile";
    private UserService userService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.admin_profile_activity);

        userService = UserService.getInstance(this);

        // Get user_id from Intent
        boolean testMode = getIntent().getBooleanExtra("TEST_MODE", false);
        currentUserId = getIntent().getIntExtra("user_id", -1);
        if (currentUserId == -1) {
            Log.d(TAG, "Invalid user ID");
            Toast.makeText(this, "Invalid user ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

//        String name = getIntent().getStringExtra("userName");
//        String email = getIntent().getStringExtra("userEmail");
//        String phone = getIntent().getStringExtra("userPhone");
//        String intro = getIntent().getStringExtra("userIntro");
//        int imageId = getIntent().getIntExtra("profileImageId", R.drawable.ic_profile_placeholder);

        // UI references
        nameView = findViewById(R.id.profileName);
        idView = findViewById(R.id.profileUserId);
        emailView = findViewById(R.id.profileEmail);
        phoneView = findViewById(R.id.profilePhone);
        introView = findViewById(R.id.profileIntro);
        profilePicture = findViewById(R.id.profilePicture); // optional

        int imageResId = getIntent().getIntExtra("profileImageId", R.drawable.ic_profile_placeholder);
        profilePicture.setImageResource(imageResId);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, v.getPaddingBottom());
            return insets;
        });

        // Load user info
        userService.findUserById(
                currentUserId,
                new OnSuccessListener<UserData>() {
                    @Override
                    public void onSuccess(UserData user) {
                        nameView.setText(user.getName());
                        idView.setText("User ID: " + user.getId());
                        emailView.setText("Email: " + user.getEmail());
                        phoneView.setText("Phone: " + user.getPhoneNum());
                        introView.setText(user.getIntroduction());
                        getSupportActionBar().setTitle(user.getName() + "'s Profile");
                    }
                },
                new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.d(TAG, "Failed to load profile: " + e.getMessage());
                        Toast.makeText(Admin_Profile_activity.this, "Failed to load profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        finish();
                    }
                }
        );


        toolbar.setNavigationOnClickListener(v -> {
            // Log the navigation click for Espresso to verify
            Log.d(TAG, "Navigate up clicked, finishing Activity");
            finish();
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            Log.d(TAG, "Navigate up clicked, finishing Activity");
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
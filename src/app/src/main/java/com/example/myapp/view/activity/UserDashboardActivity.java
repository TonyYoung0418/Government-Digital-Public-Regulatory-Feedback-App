package com.example.myapp.view.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.myapp.R;

public class UserDashboardActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "user_id";

    private int userId;
    // Declare all card components
    private CardView cardProfile, cardFeedback, cardRegulations, cardSearch;

    // Declare status text components
    private TextView textProfileStatus, textFeedbackCount, textRegulationsStatus, textSearchStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        // Retrieve user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        userId = prefs.getInt(KEY_USER_ID, -1);

        if (userId < 0) {
            Toast.makeText(this, "User ID missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize all card views
        initializeViews();

        // Set click listeners for all cards
        setClickListeners();

        // Update display information from data source
        updateDashboardInfo();
    }

    private void initializeViews() {
        // Initialize cards
        cardProfile = findViewById(R.id.card_profile);
        cardFeedback = findViewById(R.id.card_feedback);
        cardRegulations = findViewById(R.id.card_regulations);
        cardSearch = findViewById(R.id.card_search);

        // Initialize text views
        textProfileStatus = findViewById(R.id.text_profile_status);
        textFeedbackCount = findViewById(R.id.text_feedback_count);
        textRegulationsStatus = findViewById(R.id.text_regulations_status);
        textSearchStatus = findViewById(R.id.text_search_status);
    }

    private void setClickListeners() {
        // Set click listeners for all cards
        cardProfile.setOnClickListener(this);
        cardFeedback.setOnClickListener(this);
        cardRegulations.setOnClickListener(this);
        cardSearch.setOnClickListener(this);
    }

    private void updateDashboardInfo() {
        // Should fetch actual information from data source

        // Set profile status
        textProfileStatus.setText("View details");

        // Set feedback count
        textFeedbackCount.setText("Feedback Record");

        // Set regulations browsing prompt
        textRegulationsStatus.setText("Browse all");

        // Set search prompt
        textSearchStatus.setText("Find regulations");
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.card_profile) {
            // Navigate to profile page
            Intent intent = new Intent(this, Profile_activity.class);
            startActivity(intent);
        } else if (id == R.id.card_feedback) {
            // Navigate to feedback page
            Intent intent = new Intent(this, MyFeedback_Activity.class);
            startActivity(intent);
        } else if (id == R.id.card_regulations) {
            // Navigate to regulations browsing page
            Intent intent = new Intent(this, BrowseActivity.class);
            startActivity(intent);
        } else if (id == R.id.card_search) {
            // Navigate to search page
            Intent intent = new Intent(this, Search_Activity.class);
            startActivity(intent);
        }
    }
}
package com.example.myapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.myapp.R;

public class UserDashboardActivity extends AppCompatActivity implements View.OnClickListener {

    private int userId;
    // Declare all card components
    private CardView cardProfile, cardFeedback, cardRegulations, cardSearch;

    // Declare status text components
    private TextView textProfileStatus, textFeedbackCount, textRegulationsStatus, textSearchStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        userId = getIntent().getIntExtra("USER_ID", -1);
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
        textFeedbackCount.setText("2 Active");

        // Set regulations browsing prompt
        textRegulationsStatus.setText("Browse all");

        // Set search prompt
        textSearchStatus.setText("Find regulations");
    }

    @Override
    public void onClick(View v) {
        Intent intent = null;
        int id = v.getId();

        if (id == R.id.card_profile) {
            // Navigate to profile page
            intent = new Intent(this, Profile_activity.class);
        } else if (id == R.id.card_feedback) {
            // Navigate to feedback page
            intent = new Intent(this, MyFeedback_Activity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        } else if (id == R.id.card_regulations) {
            // Navigate to regulations browsing page
            intent = new Intent(this, BrowseActivity.class);
        } else if (id == R.id.card_search) {
            // Navigate to search page
            intent = new Intent(this, Search_Activity.class);
        }

        if (intent != null) {
            startActivity(intent);
        }
    }
}
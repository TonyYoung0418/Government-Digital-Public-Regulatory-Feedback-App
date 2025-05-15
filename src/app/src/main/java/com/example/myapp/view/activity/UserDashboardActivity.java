package com.example.myapp.view.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.myapp.R;

/**
 * Activity for displaying the user dashboard with navigation cards and an AI chat button.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Retrieving the current user ID from SharedPreferences</li>
 *   <li>Initializing dashboard cards and status text views</li>
 *   <li>Handling click events to navigate to profile, feedback, regulations, search, and AI chat screens</li>
 *   <li>Updating the dashboard display information</li>
 * </ul>
 *
 * @author Chengxu Yang u7954427
 */
public class UserDashboardActivity extends AppCompatActivity implements View.OnClickListener {

    // SharedPreferences file and key for storing user ID
    private static final String PREFS_NAME   = "UserPrefs";
    private static final String KEY_USER_ID  = "user_id";

    // ID of the logged-in user
    private int userId;

    // Dashboard card views for navigation
    private CardView cardProfile, cardFeedback, cardRegulations, cardSearch;

    // Button for launching AI chat
    private ImageButton buttonChatAI;

    // Status text views displayed on each card
    private TextView textProfileStatus, textFeedbackCount, textRegulationsStatus, textSearchStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        // Retrieve user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        userId = prefs.getInt(KEY_USER_ID, -1);

        // If no valid user ID is found, inform the user and close the activity
        if (userId < 0) {
            Toast.makeText(this, "User ID missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Find and bind all views
        initializeViews();

        // Register click listeners for dashboard items
        setClickListeners();

        // Populate status texts on dashboard cards
        updateDashboardInfo();
    }

    /**
     * Finds all relevant views by their IDs.
     */
    private void initializeViews() {
        cardProfile        = findViewById(R.id.card_profile);
        cardFeedback       = findViewById(R.id.card_feedback);
        cardRegulations    = findViewById(R.id.card_regulations);
        cardSearch         = findViewById(R.id.card_search);

        textProfileStatus     = findViewById(R.id.text_profile_status);
        textFeedbackCount     = findViewById(R.id.text_feedback_count);
        textRegulationsStatus = findViewById(R.id.text_regulations_status);
        textSearchStatus      = findViewById(R.id.text_search_status);

        buttonChatAI        = findViewById(R.id.button_chat_ai);
    }

    /**
     * Sets this activity as the click listener for all cards and the AI chat button.
     */
    private void setClickListeners() {
        cardProfile.setOnClickListener(this);
        cardFeedback.setOnClickListener(this);
        cardRegulations.setOnClickListener(this);
        cardSearch.setOnClickListener(this);
        buttonChatAI.setOnClickListener(this);
    }

    /**
     * Updates the status text displayed on each dashboard card.
     * These values could be fetched from a data source if needed.
     */
    private void updateDashboardInfo() {
        textProfileStatus.setText("View details");
        textFeedbackCount.setText("Feedback Record");
        textRegulationsStatus.setText("Browse all");
        textSearchStatus.setText("Find regulations");
    }

    /**
     * Handles click events for all dashboard cards and the AI chat button.
     * Navigates to the corresponding activity.
     */
    @Override
    public void onClick(View v) {
        Intent intent;
        int id = v.getId();

        if (id == R.id.card_profile) {
            intent = new Intent(this, Profile_activity.class);
        } else if (id == R.id.card_feedback) {
            intent = new Intent(this, MyFeedback_Activity.class);
        } else if (id == R.id.card_regulations) {
            intent = new Intent(this, BrowseActivity.class);
        } else if (id == R.id.card_search) {
            intent = new Intent(this, Search_Activity.class);
        } else if (id == R.id.button_chat_ai) {
            intent = new Intent(this, ChatActivity.class);
        } else {
            return;  // No matching view ID
        }
        startActivity(intent);
    }
}

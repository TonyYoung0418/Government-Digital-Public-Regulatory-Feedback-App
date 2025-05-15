package com.example.myapp.view.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.service.FeedbackService;
import com.example.myapp.view.adapter.FeedbackDataAdapter;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for displaying the current user's feedback entries.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Edge-to-edge layout configuration</li>
 *   <li>Retrieving user ID from SharedPreferences</li>
 *   <li>Applying window insets to accommodate system bars</li>
 *   <li>Toolbar setup with up-navigation</li>
 *   <li>Loading feedback entries for the logged-in user via FeedbackService</li>
 *   <li>Displaying feedback in a ListView using FeedbackDataAdapter</li>
 * </ul>
 *
 * @author Chengxu Yang u7954427
 */
public class MyFeedback_Activity extends AppCompatActivity {

    // Tag for logging
    private static final String TAG = "MyFeedback_Activity";
    // SharedPreferences file name
    private static final String PREFS_NAME = "UserPrefs";
    // Key for stored user ID
    private static final String KEY_USER_ID = "user_id";

    // The ID of the current user
    private int userId;
    // Adapter for displaying feedback entries
    private FeedbackDataAdapter adapter;
    // Service to fetch feedback data
    private FeedbackService feedbackService;
    // List to hold feedback entries
    private List<FeedbackData1> feedbackList;
    // ListView to render the feedback entries
    private ListView listView;
    // TextView to show description or empty state
    private TextView descriptionText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge layout for immersive UI
        EdgeToEdge.enable(this);
        // Inflate the layout for this activity
        setContentView(R.layout.activity_my_feedback);

        // Retrieve the stored user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        userId = prefs.getInt(KEY_USER_ID, -1);

        // If no valid user ID is found, log and exit
        if (userId == -1) {
            Log.d(TAG, "User ID missing!");
            Toast.makeText(this, "User ID missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Apply window inset padding to the main container
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
                    return insets;
                }
        );

        // Set up the top App Bar and enable the back arrow
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize the FeedbackService for data operations
        feedbackService = new FeedbackService(this);

        // Bind views for the feedback list and description text
        listView = findViewById(R.id.listViewFeedback);
        descriptionText = findViewById(R.id.descriptionText);

        // Prepare an empty list to hold the user's feedback
        feedbackList = new ArrayList<>();

        // Fetch feedback entries for the current user and attach to adapter
        adapter = new FeedbackDataAdapter(
                this,
                feedbackService.getAllFeedbackByOneUser(userId)
        );
        // Set the adapter on the ListView to display entries
        listView.setAdapter(adapter);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle toolbar back/up button by finishing this activity
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

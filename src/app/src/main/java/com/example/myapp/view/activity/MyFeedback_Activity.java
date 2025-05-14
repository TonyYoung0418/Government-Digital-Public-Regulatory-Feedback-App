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

public class MyFeedback_Activity extends AppCompatActivity {

    private static final String TAG = "MyFeedback_Activity";
    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "user_id";

    private int userId;
    private FeedbackDataAdapter adapter;
    private FeedbackService feedbackService;
    private List<FeedbackData1> feedbackList;
    private ListView listView;
    private TextView descriptionText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge layout
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_feedback);

        // Retrieve user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        userId = prefs.getInt(KEY_USER_ID, -1);

        if (userId == -1) {
            Log.d(TAG, "User ID missing!");
            Toast.makeText(this, "User ID missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Apply padding for status bar and navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
                    return insets;
                }
        );

        // Set up the top App Bar with a back arrow
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize FeedbackService with context
        feedbackService = new FeedbackService(this);

        // Initialize views
        listView = findViewById(R.id.listViewFeedback);
        descriptionText = findViewById(R.id.descriptionText);

        // Initialize list and adapter
        feedbackList = new ArrayList<>();

        // Regular users can only view their own feedback
        adapter = new FeedbackDataAdapter(this, feedbackService.getAllFeedbackByOneUser(userId));
        listView.setAdapter(adapter);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
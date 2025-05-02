package com.example.myapp.view.activity;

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

        // Initialize FeedbackService
        feedbackService = new FeedbackService();

        // Initialize views
        listView = findViewById(R.id.listViewFeedback);
        descriptionText = findViewById(R.id.descriptionText);

        // Initialize empty list and adapter
        feedbackList = new ArrayList<>();
        adapter = new FeedbackDataAdapter(this, feedbackList);
        listView.setAdapter(adapter);

        // Load data from Firebase
        loadFeedbackData();
    }

    /**
     * Loads feedback data from Firebase
     */
    private void loadFeedbackData() {
        // Display loading state
        if (descriptionText != null) {
            descriptionText.setText("Loading your feedback submissions...");
        }

        // Asynchronously load data
        feedbackService.getAllFeedbackAsync(new FeedbackService.FeedbackDataCallback() {
            @Override
            public void onComplete(boolean success, List<FeedbackData1> feedbacks) {
                // Update UI on the main thread
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // Restore description text
                        if (descriptionText != null) {
                            descriptionText.setText("Your recent feedback submissions");
                        }

                        if (success && feedbacks != null && !feedbacks.isEmpty()) {
                            // Data loaded successfully
                            feedbackList.clear();
                            feedbackList.addAll(feedbacks);
                            adapter.notifyDataSetChanged();
                            Log.d(TAG, "Successfully loaded " + feedbacks.size() + " feedback entries");
                        } else {
                            // Data is empty or loading failed
                            if (!success) {
                                Toast.makeText(MyFeedback_Activity.this,
                                        "Failed to load feedback data. Please try again later.",
                                        Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "Failed to load feedback data");
                            } else {
                                Toast.makeText(MyFeedback_Activity.this,
                                        "No feedback submissions found.",
                                        Toast.LENGTH_SHORT).show();
                                Log.d(TAG, "No feedback data found");
                            }
                        }
                    }
                });
            }
        });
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
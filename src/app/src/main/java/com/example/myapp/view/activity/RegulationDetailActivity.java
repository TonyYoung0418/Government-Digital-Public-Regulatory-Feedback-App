package com.example.myapp.view.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.service.FeedbackService;
import com.example.myapp.service.RegulationService;
import com.example.myapp.util.FeedbackSimulator;
import com.example.myapp.view.adapter.FeedbackAdapter;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Activity for displaying regulation details and enabling feedback submission.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Retrieving regulation details via Intent extras</li>
 *   <li>Loading existing feedback with FeedbackService’s LiveData observer</li>
 *   <li>Displaying feedback in a RecyclerView with a DividerItemDecoration</li>
 *   <li>Submitting new feedback entries without direct Firebase calls</li>
 *   <li>Simulating live feedback updates using FeedbackSimulator</li>
 *   <li>Generating unique IDs for feedback and persisting user settings</li>
 * </ul>
 *
 * @author Chengxu Yang u7954427
 */
public class RegulationDetailActivity extends AppCompatActivity {

    public static final String EXTRA_REGULATION_ID        = "extra_regulation_id";
    public static final String EXTRA_REGULATION_NAME      = "extra_regulation_name";
    public static final String EXTRA_REGULATION_CATEGORY  = "extra_regulation_category";
    public static final String EXTRA_REGULATION_CONTENT   = "extra_regulation_content";
    /** Category ID for the regulation */
    public static final String EXTRA_CATEGORY_ID          = "extra_regulation_category_id";

    // UI references
    private TextView    textRegulationId, textCategory, textRegulationName, textContent, textNoFeedback;
    private TextView    editTextFeedback;
    private Button      buttonSubmitFeedback;
    private RecyclerView recyclerViewFeedback;
    private ProgressBar progressBar, submitProgress;

    // Adapter and data list
    private FeedbackAdapter feedbackAdapter;
    private List<FeedbackData1> feedbackList;

    // Services
    private FeedbackService feedbackService;
    private RegulationService regulationService;

    // Simulation of live feedback toggling
    private FeedbackSimulator toggleSimulator;

    private int regulationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regulation_detail);

        // Initialize FeedbackService for data operations
        feedbackService = new FeedbackService(this);

        // Bind UI components to their XML counterparts
        textRegulationId     = findViewById(R.id.textRegulationId);
        textCategory         = findViewById(R.id.textCategory);
        textRegulationName   = findViewById(R.id.textRegulationName);
        textContent          = findViewById(R.id.textContent);
        editTextFeedback     = findViewById(R.id.editTextFeedback);
        buttonSubmitFeedback = findViewById(R.id.buttonSubmitFeedback);
        recyclerViewFeedback = findViewById(R.id.recyclerViewFeedback);
        progressBar          = findViewById(R.id.progressBar);
        submitProgress       = findViewById(R.id.submitProgress);
        textNoFeedback       = findViewById(R.id.textNoFeedback);

        // Set up RecyclerView with a vertical layout and dividers
        feedbackList = new java.util.ArrayList<>();
        recyclerViewFeedback.setLayoutManager(new LinearLayoutManager(this));
        feedbackAdapter = new FeedbackAdapter(this, feedbackList);
        recyclerViewFeedback.setAdapter(feedbackAdapter);
        recyclerViewFeedback.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        );

        // Retrieve the regulation ID from Intent extras
        regulationId = getIntent().getIntExtra(EXTRA_REGULATION_ID, -1);
        Log.d("RegDetail", "regulationId: " + regulationId);

        // Start a simulator to generate live feedback for UI demonstration
        int idForToggle = generateFeedbackId();
        FeedbackData1 toggleFeedback = new FeedbackData1(
                idForToggle,
                regulationId,
                "Toggling feedback",
                true,
                new com.google.firebase.Timestamp(new Date()),
                getCurrentUserId()
        );
        toggleSimulator = new FeedbackSimulator(feedbackService, toggleFeedback);
        toggleSimulator.start();

        // Observe LiveData from FeedbackService to update UI on change
        feedbackService.getFeedbackLiveData().observe(this, new Observer<List<FeedbackData1>>() {
            @Override
            public void onChanged(List<FeedbackData1> list) {
                // Filter and sort feedback entries for this regulation
                List<FeedbackData1> filtered = list.stream()
                        .filter(f -> f.getRegulation() == regulationId)
                        .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                        .collect(Collectors.toList());

                feedbackAdapter.setData(filtered);
                textNoFeedback.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });

        // Validate regulation ID and populate header fields
        if (regulationId < 0) {
            Log.d("RegDetail", "Invalid regulation ID");
            Toast.makeText(this, "Invalid regulation ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        textRegulationId.setText(String.valueOf(regulationId));
        textCategory.setText(getIntent().getStringExtra(EXTRA_REGULATION_CATEGORY));
        textRegulationName.setText(getIntent().getStringExtra(EXTRA_REGULATION_NAME));
        textContent.setText(getIntent().getStringExtra(EXTRA_REGULATION_CONTENT));

        // Handle feedback submission on button click
        buttonSubmitFeedback.setOnClickListener(v -> {
            String content = editTextFeedback.getText().toString().trim();
            if (!TextUtils.isEmpty(content)) {
                submitFeedback(content);
                editTextFeedback.setText("");
            } else {
                Log.d("RegDetail", "Please enter your feedback");
                Toast.makeText(this, "Please enter your feedback", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Submit new feedback via FeedbackService and update the list immediately.
     */
    private void submitFeedback(String content) {
        // Show submission progress and disable the button
        submitProgress.setVisibility(View.VISIBLE);
        buttonSubmitFeedback.setEnabled(false);

        // Create a new FeedbackData1 object
        int newId = generateFeedbackId();
        int userId = getCurrentUserId();
        FeedbackData1 feedback = new FeedbackData1(
                newId,
                regulationId,
                content,
                true,
                new com.google.firebase.Timestamp(new Date()),
                userId
        );

        // Add feedback through the service
        feedbackService.addFeedback(feedback);

        // Prepend to list and notify adapter
        feedbackList.add(0, feedback);
        feedbackAdapter.notifyItemInserted(0);
        recyclerViewFeedback.scrollToPosition(0);
        textNoFeedback.setVisibility(View.GONE);

        // Reset UI state
        submitProgress.setVisibility(View.GONE);
        buttonSubmitFeedback.setEnabled(true);
        Log.d("RegDetail", "Feedback submitted");
        Toast.makeText(this, "Feedback submitted", Toast.LENGTH_SHORT).show();
    }

    /**
     * Generate a unique feedback ID based on existing feedback entries.
     */
    private int generateFeedbackId() {
        return feedbackService.getAllFeedback().stream()
                .mapToInt(FeedbackData1::getId)
                .max()
                .orElse(200000) + 1;
    }

    /**
     * Retrieve the current user ID from SharedPreferences.
     */
    private int getCurrentUserId() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        return prefs.getInt("user_id", -1);
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Handle Up button in toolbar
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Stop the feedback simulator when activity is destroyed
        if (toggleSimulator != null) {
            toggleSimulator.stop();
        }
    }
}

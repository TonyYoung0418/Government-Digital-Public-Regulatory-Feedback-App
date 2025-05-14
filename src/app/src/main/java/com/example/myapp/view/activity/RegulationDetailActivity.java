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
 * Activity for displaying regulation details and feedback submission.
 * Uses FeedbackService for all feedback operations (no direct Firebase calls).
 * Retrieves current user ID from SharedPreferences.
 */
public class RegulationDetailActivity extends AppCompatActivity {

    public static final String EXTRA_REGULATION_ID = "extra_regulation_id";
    public static final String EXTRA_REGULATION_NAME = "extra_regulation_name";
    public static final String EXTRA_REGULATION_CATEGORY = "extra_regulation_category";
    public static final String EXTRA_REGULATION_CONTENT = "extra_regulation_content";
    /** Category ID for the regulation */
    public static final String EXTRA_CATEGORY_ID = "extra_regulation_category_id";

    private TextView textRegulationId, textCategory, textRegulationName, textContent, textNoFeedback;
    private TextView editTextFeedback;
    private Button buttonSubmitFeedback;
    private RecyclerView recyclerViewFeedback;
    private ProgressBar progressBar, submitProgress;
    private FeedbackAdapter feedbackAdapter;
    private List<FeedbackData1> feedbackList;
    private FeedbackService feedbackService;
    private int regulationId;

    private FeedbackSimulator toggleSimulator;
    private RegulationService regulationService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regulation_detail);

        // Initialize FeedbackService
        feedbackService = new FeedbackService(this);


        // Bind views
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

        // RecyclerView setup
        feedbackList = new java.util.ArrayList<>();
        LinearLayoutManager lm = new LinearLayoutManager(this);
        recyclerViewFeedback.setLayoutManager(new LinearLayoutManager(this));
        feedbackAdapter = new FeedbackAdapter(this, feedbackList);
        recyclerViewFeedback.setAdapter(feedbackAdapter);
        recyclerViewFeedback.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        regulationId = getIntent().getIntExtra(EXTRA_REGULATION_ID, -1);

        Log.d("RegDetail", "regulationId: " + regulationId);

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

        feedbackService.getFeedbackLiveData().observe(this, new Observer<List<FeedbackData1>>() {
            @Override
            public void onChanged(List<FeedbackData1> list) {
                List<FeedbackData1> filtered = list.stream()
                        .filter(f -> f.getRegulation() == regulationId)
                        .sorted((a,b)-> b.getTimestamp().compareTo(a.getTimestamp()))
                        .collect(Collectors.toList());

                feedbackAdapter.setData(filtered);
                textNoFeedback.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });


        // Get regulation details from Intent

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

        // Load existing feedback
        feedbackService.getFeedbackLiveData().observe(this, list -> {
            List<FeedbackData1> filtered = list.stream()
                    .filter(f -> f.getRegulation() == regulationId)
                    .sorted((a,b)->b.getTimestamp().compareTo(a.getTimestamp()))
                    .collect(Collectors.toList());
            feedbackAdapter.setData(filtered);
            textNoFeedback.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        });

        // Submit feedback listener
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
     * Load and display feedback filtered by regulationId using FeedbackService.
     */
    private void loadFeedbackForRegulation(int regulationId) {
        progressBar.setVisibility(View.VISIBLE);
        textNoFeedback.setVisibility(View.GONE);

        List<FeedbackData1> all = feedbackService.getAllFeedback();
        List<FeedbackData1> filtered = all.stream()
                .filter(f -> f.getRegulation() == regulationId)
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .collect(Collectors.toList());

        progressBar.setVisibility(View.GONE);
        if (!filtered.isEmpty()) {
            feedbackList.clear();
            feedbackList.addAll(filtered);
            feedbackAdapter.notifyDataSetChanged();
            textNoFeedback.setVisibility(View.GONE);
        } else {
            textNoFeedback.setText("No feedback yet. Be the first to comment!");
            textNoFeedback.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Submit new feedback via FeedbackService without direct Firebase calls.
     */
    private void submitFeedback(String content) {
        submitProgress.setVisibility(View.VISIBLE);
        buttonSubmitFeedback.setEnabled(false);

        int newId = generateFeedbackId();
        int userId = getCurrentUserId();
        FeedbackData1 feedback = new FeedbackData1(
                newId, regulationId, content,
                true, new com.google.firebase.Timestamp(new Date()), userId
        );

        feedbackService.addFeedback(feedback);

        // Update UI immediately
        feedbackList.add(0, feedback);
        feedbackAdapter.notifyItemInserted(0);
        recyclerViewFeedback.scrollToPosition(0);
        textNoFeedback.setVisibility(View.GONE);

        submitProgress.setVisibility(View.GONE);
        buttonSubmitFeedback.setEnabled(true);
        Log.d("RegDetail", "Feedback submitted");
        Toast.makeText(this, "Feedback submitted", Toast.LENGTH_SHORT).show();
    }

    /**
     * Generate a new feedback ID based on existing list
     */
    private int generateFeedbackId() {
        return feedbackService.getAllFeedback().stream()
                .mapToInt(FeedbackData1::getId)
                .max()
                .orElse(200000) + 1;
    }

    /**
     * Retrieve current user ID from SharedPreferences
     */
    private int getCurrentUserId() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        return prefs.getInt("user_id", -1);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (toggleSimulator != null) {
            toggleSimulator.stop();
        }
    }


}

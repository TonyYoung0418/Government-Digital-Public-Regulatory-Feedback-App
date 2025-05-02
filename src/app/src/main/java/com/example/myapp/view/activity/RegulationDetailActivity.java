package com.example.myapp.view.activity;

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
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.view.adapter.FeedbackAdapter;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Activity for displaying regulation details and feedback submission.
 */
public class RegulationDetailActivity extends AppCompatActivity {

    private static final String TAG = "RegulationDetailActivity";

    // Intent extra keys
    public static final String EXTRA_REGULATION_ID = "extra_regulation_id";
    public static final String EXTRA_REGULATION_NAME = "extra_regulation_name";
    public static final String EXTRA_REGULATION_CATEGORY = "extra_regulation_category";
    public static final String EXTRA_REGULATION_CONTENT = "extra_regulation_content";
    public static final String EXTRA_CATEGORY_ID = "extra_category_id";

    // UI components
    private TextView textRegulationId;
    private TextView textCategory;
    private TextView textRegulationName;
    private TextView textContent;
    private TextInputEditText editTextFeedback;
    private Button buttonSubmitFeedback;
    private RecyclerView recyclerViewFeedback;
    private FeedbackAdapter feedbackAdapter;
    private ProgressBar progressBar;
    private ProgressBar submitProgress;
    private TextView textNoFeedback;

    // Data
    private int regulationId;
    private List<FeedbackData1> feedbackList;
    private FirebaseFirestore db;

    // Flags
    private boolean isLoadingMore = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regulation_detail);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Initialize toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Bind views
        textRegulationId = findViewById(R.id.textRegulationId);
        textCategory = findViewById(R.id.textCategory);
        textRegulationName = findViewById(R.id.textRegulationName);
        textContent = findViewById(R.id.textContent);
        editTextFeedback = findViewById(R.id.editTextFeedback);
        buttonSubmitFeedback = findViewById(R.id.buttonSubmitFeedback);
        recyclerViewFeedback = findViewById(R.id.recyclerViewFeedback);
        progressBar = findViewById(R.id.progressBar);
        submitProgress = findViewById(R.id.submitProgress);
        textNoFeedback = findViewById(R.id.textNoFeedback);

        // Initialize feedback list
        feedbackList = new ArrayList<>();

        // Setup RecyclerView for feedback
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerViewFeedback.setLayoutManager(layoutManager);
        feedbackAdapter = new FeedbackAdapter(this, feedbackList);
        recyclerViewFeedback.setAdapter(feedbackAdapter);

        // 重要：设置嵌套滚动
        recyclerViewFeedback.setNestedScrollingEnabled(true);
        // 不固定大小，允许动态变化
        recyclerViewFeedback.setHasFixedSize(false);
        // 设置动画
        recyclerViewFeedback.setItemAnimator(new androidx.recyclerview.widget.DefaultItemAnimator());
        // 添加分割线
        recyclerViewFeedback.addItemDecoration(new DividerItemDecoration(this, LinearLayoutManager.VERTICAL));

        // Add scroll listener to load more items when reaching the bottom
        recyclerViewFeedback.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                // Check if scrolled to bottom and not already loading more items
                if (!isLoadingMore && dy > 0) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                            && firstVisibleItemPosition >= 0) {
                        // Load more feedback
                        loadMoreFeedback();
                    }
                }
            }
        });

        // Get regulation data from intent
        if (getIntent() != null) {
            regulationId = getIntent().getIntExtra(EXTRA_REGULATION_ID, -1);
            String name = getIntent().getStringExtra(EXTRA_REGULATION_NAME);
            String category = getIntent().getStringExtra(EXTRA_REGULATION_CATEGORY);
            String content = getIntent().getStringExtra(EXTRA_REGULATION_CONTENT);

            if (regulationId != -1) {
                displayRegulationDetails(regulationId, name, category, content);

                // Add debug logs
                Log.d(TAG, "Loading feedback for regulation ID: " + regulationId);
                Log.d(TAG, "Regulation ID type: " + ((Object)regulationId).getClass().getSimpleName());

                loadFeedbackForRegulation(regulationId);
            } else {
                Toast.makeText(this, "Error: Invalid regulation ID", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "Error: Regulation details not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Set up submit button click listener
        buttonSubmitFeedback.setOnClickListener(v -> {
            String feedback = editTextFeedback.getText().toString().trim();
            if (!TextUtils.isEmpty(feedback)) {
                // Create and save a new feedback
                submitFeedback(feedback);

                // Clear the feedback input field
                editTextFeedback.setText("");
            } else {
                Toast.makeText(RegulationDetailActivity.this,
                        "Please enter your feedback", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Display the regulation details in the UI
     */
    private void displayRegulationDetails(int id, String name, String category, String content) {
        // Display the regulation details in the UI
        textRegulationId.setText(String.valueOf(id));
        textCategory.setText(category);
        textRegulationName.setText(name);
        textContent.setText(content);

        // Update toolbar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(name);
        }
    }

    /**
     * Load all feedback for the current regulation from Firebase
     */
    private void loadFeedbackForRegulation(int regulationId) {
        // Show loading state
        progressBar.setVisibility(View.VISIBLE);
        textNoFeedback.setVisibility(View.GONE);

        // Clear existing list using adapter's method
        feedbackAdapter.clearData();

        // Log all collection data for debugging
        db.collection("feedbackT")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        Log.d(TAG, "Total documents in feedbackT: " + task.getResult().size());

                        // Now try direct regulation_id query
                        directLoadFeedbackByRegulationId(regulationId);
                    } else {
                        Log.e(TAG, "Error listing all documents", task.getException());
                        progressBar.setVisibility(View.GONE);
                        textNoFeedback.setVisibility(View.VISIBLE);
                        textNoFeedback.setText("Error loading feedback. Please try again later.");
                    }
                });
    }

    /**
     * Load feedback directly by regulation_id
     */
    private void directLoadFeedbackByRegulationId(int regulationId) {
        // Try different data types for regulation_id
        CollectionReference feedbackCollection = db.collection("feedbackT");

        // Use multiple queries with different data types
        Task<QuerySnapshot> intQuery = feedbackCollection
                .whereEqualTo("regulation_id", regulationId)
                .limit(100)  // 增大查询限制
                .get();

        Task<QuerySnapshot> longQuery = feedbackCollection
                .whereEqualTo("regulation_id", (long)regulationId)
                .limit(100)  // 增大查询限制
                .get();

        Task<QuerySnapshot> stringQuery = feedbackCollection
                .whereEqualTo("regulation_id", String.valueOf(regulationId))
                .limit(100)  // 增大查询限制
                .get();

        // Execute all queries and process results
        ArrayList<FeedbackData1> results = new ArrayList<>();

        intQuery.addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                    try {
                        FeedbackData1 feedback = parseFeedbackDocument(doc, regulationId);
                        if (feedback != null) {
                            results.add(feedback);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing doc: " + doc.getId(), e);
                    }
                }

                Log.d(TAG, "Int query found " + task.getResult().size() + " results");
            }

            // After int query completes, process long query
            longQuery.addOnCompleteListener(longTask -> {
                if (longTask.isSuccessful() && longTask.getResult() != null) {
                    for (DocumentSnapshot doc : longTask.getResult().getDocuments()) {
                        try {
                            // Check if we already added this document (by ID)
                            boolean alreadyAdded = false;
                            for (FeedbackData1 existing : results) {
                                if (existing.getId() == Integer.parseInt(doc.getId())) {
                                    alreadyAdded = true;
                                    break;
                                }
                            }

                            if (!alreadyAdded) {
                                FeedbackData1 feedback = parseFeedbackDocument(doc, regulationId);
                                if (feedback != null) {
                                    results.add(feedback);
                                }
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing doc: " + doc.getId(), e);
                        }
                    }

                    Log.d(TAG, "Long query found " + longTask.getResult().size() + " results");
                }

                // After long query completes, process string query
                stringQuery.addOnCompleteListener(stringTask -> {
                    if (stringTask.isSuccessful() && stringTask.getResult() != null) {
                        for (DocumentSnapshot doc : stringTask.getResult().getDocuments()) {
                            try {
                                // Check if we already added this document
                                boolean alreadyAdded = false;
                                for (FeedbackData1 existing : results) {
                                    if (existing.getId() == Integer.parseInt(doc.getId())) {
                                        alreadyAdded = true;
                                        break;
                                    }
                                }

                                if (!alreadyAdded) {
                                    FeedbackData1 feedback = parseFeedbackDocument(doc, regulationId);
                                    if (feedback != null) {
                                        results.add(feedback);
                                    }
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing doc: " + doc.getId(), e);
                            }
                        }

                        Log.d(TAG, "String query found " + stringTask.getResult().size() + " results");
                    }

                    // All queries completed, update UI
                    progressBar.setVisibility(View.GONE);

                    if (!results.isEmpty()) {
                        // Sort by timestamp
                        results.sort((f1, f2) -> {
                            if (f1.getTimestamp() == null || f2.getTimestamp() == null) return 0;
                            return f2.getTimestamp().compareTo(f1.getTimestamp());
                        });

                        // Update the adapter with all results
                        feedbackList.clear();
                        feedbackList.addAll(results);
                        feedbackAdapter.notifyDataSetChanged();
                        textNoFeedback.setVisibility(View.GONE);

                        Log.d(TAG, "Total feedback loaded: " + results.size());
                    } else {
                        textNoFeedback.setVisibility(View.VISIBLE);
                        textNoFeedback.setText("No feedback yet. Be the first to provide feedback!");
                    }
                });
            });
        });
    }

    /**
     * Parse a Firestore document into a FeedbackData1 object
     */
    private FeedbackData1 parseFeedbackDocument(DocumentSnapshot document, int regulationId) {
        try {
            // Get fields with type consideration
            int feedbackId;
            int docRegulationId;

            // Try to get feedback_id
            Object feedbackIdObj = document.get("feedback_id");
            if (feedbackIdObj instanceof Long) {
                feedbackId = ((Long) feedbackIdObj).intValue();
            } else if (feedbackIdObj instanceof Integer) {
                feedbackId = (Integer) feedbackIdObj;
            } else if (feedbackIdObj instanceof String) {
                feedbackId = Integer.parseInt((String) feedbackIdObj);
            } else {
                try {
                    feedbackId = Integer.parseInt(document.getId());
                } catch (NumberFormatException e) {
                    feedbackId = (int)(System.currentTimeMillis() % 1000000);
                }
            }

            // Try to get regulation_id
            Object regulationIdObj = document.get("regulation_id");
            if (regulationIdObj instanceof Long) {
                docRegulationId = ((Long) regulationIdObj).intValue();
            } else if (regulationIdObj instanceof Integer) {
                docRegulationId = (Integer) regulationIdObj;
            } else if (regulationIdObj instanceof String) {
                docRegulationId = Integer.parseInt((String) regulationIdObj);
            } else {
                docRegulationId = regulationId; // Use passed ID
            }

            String content = document.getString("content");
            boolean isPublic = Boolean.TRUE.equals(document.getBoolean("is_public"));
            Timestamp timestamp = document.getTimestamp("timestamp");

            // Try to get user_id
            int userId;
            Object userIdObj = document.get("user_id");
            if (userIdObj instanceof Long) {
                userId = ((Long) userIdObj).intValue();
            } else if (userIdObj instanceof Integer) {
                userId = (Integer) userIdObj;
            } else if (userIdObj instanceof String) {
                userId = Integer.parseInt((String) userIdObj);
            } else {
                userId = 0; // Default value
            }

            // Create FeedbackData1 object
            return new FeedbackData1(
                    feedbackId, docRegulationId, content,
                    isPublic, timestamp, userId);

        } catch (Exception e) {
            Log.e(TAG, "Error parsing document: " + document.getId(), e);
            return null;
        }
    }

    /**
     * Load more feedback items (for pagination)
     */
    private void loadMoreFeedback() {
        // Only if we have feedback already and not currently loading
        if (feedbackList.isEmpty() || isLoadingMore) {
            return;
        }

        isLoadingMore = true;

        // Show a footer loading indicator
        // (you would add a ProgressBar at the bottom of the list in a real implementation)

        // In a real implementation, you would track the last document timestamp
        // and use a query with startAfter() to get the next batch

        // For now, we'll just simulate loading more data
        // This is just for demonstration - in a real app you'd query Firestore

        // For debugging, just print that we tried to load more
        Log.d(TAG, "Attempting to load more feedback items");

        // Set loading flag back to false after delay
        recyclerViewFeedback.postDelayed(() -> {
            isLoadingMore = false;
        }, 1000);
    }

    /**
     * Submit a new feedback for the current regulation to Firebase
     */
    private void submitFeedback(String content) {
        // Show loading state
        submitProgress.setVisibility(View.VISIBLE);
        buttonSubmitFeedback.setEnabled(false);

        // Generate new feedback ID
        int userId = 1; // Example user ID (should be current user)
        int feedbackId = generateFeedbackId();

        // Create document fields map
        Map<String, Object> feedbackData = new HashMap<>();
        feedbackData.put("feedback_id", feedbackId);
        feedbackData.put("regulation_id", regulationId);  // Ensure integer type
        feedbackData.put("content", content);
        feedbackData.put("is_public", true);
        feedbackData.put("timestamp", new Timestamp(new Date()));
        feedbackData.put("user_id", userId);

        // Add document to Firestore
        db.collection("feedbackT")
                .document(String.valueOf(feedbackId))
                .set(feedbackData)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        // Hide loading state
                        submitProgress.setVisibility(View.GONE);
                        buttonSubmitFeedback.setEnabled(true);

                        // Show success message
                        Toast.makeText(RegulationDetailActivity.this,
                                "Feedback submitted successfully", Toast.LENGTH_SHORT).show();

                        // Create a FeedbackData1 object for the new feedback
                        FeedbackData1 newFeedback = new FeedbackData1(
                                feedbackId, regulationId, content,
                                true, new Timestamp(new Date()), userId);

                        // Add to the beginning of the list
                        feedbackList.add(0, newFeedback);
                        feedbackAdapter.notifyItemInserted(0);

                        // Scroll to top to show the new feedback
                        recyclerViewFeedback.scrollToPosition(0);

                        // Hide the "no feedback" message if it was showing
                        textNoFeedback.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Hide loading state
                        submitProgress.setVisibility(View.GONE);
                        buttonSubmitFeedback.setEnabled(true);

                        // Show error message
                        Toast.makeText(RegulationDetailActivity.this,
                                "Error submitting feedback", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Error submitting feedback", e);
                    }
                });
    }

    /**
     * Generate a unique ID for a new feedback
     */
    private int generateFeedbackId() {
        try {
            if (feedbackList.isEmpty()) {
                return 200000;
            } else {
                // Find the max ID locally and add 1
                int maxId = 0;
                for (FeedbackData1 feedback : feedbackList) {
                    if (feedback.getId() > maxId) {
                        maxId = feedback.getId();
                    }
                }
                return maxId + 1;
            }
        } catch (Exception e) {
            // Fallback to a timestamp-based ID in case of errors
            Log.e(TAG, "Error generating feedback ID", e);
            return (int) (System.currentTimeMillis() % 1000000000);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
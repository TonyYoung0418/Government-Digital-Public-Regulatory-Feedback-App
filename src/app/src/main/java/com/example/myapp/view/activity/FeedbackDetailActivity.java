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
import com.example.myapp.model.CommentData;
import com.example.myapp.service.CommentService;
import com.example.myapp.view.adapter.CommentAdapter;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Activity for displaying feedback details and comment submission.
 */
public class FeedbackDetailActivity extends AppCompatActivity {

    private static final String TAG = "FeedbackDetailActivity";

    // Intent extra keys
    public static final String EXTRA_FEEDBACK_ID = "extra_feedback_id";
    public static final String EXTRA_FEEDBACK_CONTENT = "extra_feedback_content";
    public static final String EXTRA_FEEDBACK_USER_ID = "extra_feedback_user_id";
    public static final String EXTRA_FEEDBACK_TIMESTAMP = "extra_feedback_timestamp";
    public static final String EXTRA_REGULATION_NAME = "extra_regulation_name";

    // UI components
    private TextView textFeedbackContent;
    private TextView textUserInfo;
    private TextView textTimestamp;
    private TextInputEditText editTextComment;
    private Button buttonSubmitComment;
    private RecyclerView recyclerViewComments;
    private CommentAdapter commentAdapter;
    private ProgressBar progressBar;
    private ProgressBar submitProgress;
    private TextView textNoComments;

    // Data
    private int feedbackId;
    private List<CommentData> commentList;
    private CommentService commentService;
    private SimpleDateFormat dateFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback_detail);

        // Initialize service
        commentService = new CommentService(this);
        dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

        // Initialize toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Bind views
        textFeedbackContent = findViewById(R.id.textFeedbackContent);
        textUserInfo = findViewById(R.id.textUserInfo);
        textTimestamp = findViewById(R.id.textTimestamp);
        editTextComment = findViewById(R.id.editTextComment);
        buttonSubmitComment = findViewById(R.id.buttonSubmitComment);
        recyclerViewComments = findViewById(R.id.recyclerViewComments);
        progressBar = findViewById(R.id.progressBar);
        submitProgress = findViewById(R.id.submitProgress);
        textNoComments = findViewById(R.id.textNoComments);

        // Initialize comment list
        commentList = new ArrayList<>();

        // Setup RecyclerView for comments
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerViewComments.setLayoutManager(layoutManager);
        commentAdapter = new CommentAdapter(this, commentList);
        recyclerViewComments.setAdapter(commentAdapter);

        // Add divider decoration
        recyclerViewComments.addItemDecoration(
                new DividerItemDecoration(this, LinearLayoutManager.VERTICAL));

        // Get feedback data from intent
        if (getIntent() != null) {
            feedbackId = getIntent().getIntExtra(EXTRA_FEEDBACK_ID, -1);
            String content = getIntent().getStringExtra(EXTRA_FEEDBACK_CONTENT);
            int userId = getIntent().getIntExtra(EXTRA_FEEDBACK_USER_ID, 0);
            long timestampMillis = getIntent().getLongExtra(EXTRA_FEEDBACK_TIMESTAMP, 0);
            String regulationName = getIntent().getStringExtra(EXTRA_REGULATION_NAME);

            if (feedbackId != -1) {
                displayFeedbackDetails(feedbackId, content, userId, timestampMillis);

                // Set toolbar title
                if (getSupportActionBar() != null && regulationName != null) {
                    getSupportActionBar().setTitle("Feedback on " + regulationName);
                }

                loadCommentsForFeedback(feedbackId);
            } else {
                Log.d(TAG, "Error: Invalid feedback ID");
                Toast.makeText(this, "Error: Invalid feedback ID", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Log.d(TAG, "Error: Feedback details not found");
            Toast.makeText(this, "Error: Feedback details not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Set up submit button click listener
        buttonSubmitComment.setOnClickListener(v -> {
            String comment = editTextComment.getText().toString().trim();
            if (!TextUtils.isEmpty(comment)) {
                submitComment(comment);

                // Clear the comment input field
                editTextComment.setText("");
            } else {
                Log.d(TAG, "Prompt: Please enter your comment");
                Toast.makeText(FeedbackDetailActivity.this,
                        "Please enter your comment", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Display the feedback details in the UI
     */
    private void displayFeedbackDetails(int id, String content, int userId, long timestampMillis) {
        textFeedbackContent.setText(content);
        textUserInfo.setText("User #" + userId);

        if (timestampMillis > 0) {
            Date date = new Date(timestampMillis);
            textTimestamp.setText(dateFormat.format(date));
        } else {
            textTimestamp.setText("Unknown date");
        }
    }

    /**
     * Load all comments for the current feedback from the service
     */
    private void loadCommentsForFeedback(int feedbackId) {
        // Show loading state
        progressBar.setVisibility(View.VISIBLE);
        textNoComments.setVisibility(View.GONE);

        // Clear existing list
        commentList.clear();
        commentAdapter.notifyDataSetChanged();

        try {
            // Get all comments from the service
            List<CommentData> allComments = commentService.getAllComments();

            // Filter comments for this feedback and sort by timestamp
            List<CommentData> filteredComments = allComments.stream()
                    .filter(comment -> comment.getFeedbackID() == feedbackId)
                    .sorted(Comparator.comparing(CommentData::getTimestamp))
                    .collect(Collectors.toList());

            // Hide loading indicator
            progressBar.setVisibility(View.GONE);

            if (!filteredComments.isEmpty()) {
                commentList.addAll(filteredComments);
                commentAdapter.notifyDataSetChanged();
                textNoComments.setVisibility(View.GONE);
            } else {
                // Show "no comments" message
                textNoComments.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            // Hide loading indicator
            progressBar.setVisibility(View.GONE);
            Log.e(TAG, "Error loading comments", e);
            Toast.makeText(this, "Error loading comments", Toast.LENGTH_SHORT).show();
            textNoComments.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Submit a new comment for the current feedback using the service
     */
    private void submitComment(String content) {
        // Show loading state
        submitProgress.setVisibility(View.VISIBLE);
        buttonSubmitComment.setEnabled(false);

        try {
            // Generate new comment ID
            int userId = 1; // Example user ID (should be current user)
            int commentId = generateCommentId();

            // Create new comment
            CommentData newComment = new CommentData(
                    commentId,
                    feedbackId,
                    content,
                    new Timestamp(new Date()),
                    userId
            );

            // Add comment using the service
            commentService.addComment(newComment);

            // Add to the local list and update UI
            commentList.add(newComment);
            commentAdapter.notifyItemInserted(commentList.size() - 1);

            // Scroll to the new comment
            recyclerViewComments.scrollToPosition(commentList.size() - 1);

            // Hide the "no comments" message if it was showing
            textNoComments.setVisibility(View.GONE);

            // Show success message
            Log.d(TAG, "Success: Comment submitted successfully");
            Toast.makeText(this, "Comment submitted successfully", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "Error submitting comment", e);
            Toast.makeText(this, "Error submitting comment", Toast.LENGTH_SHORT).show();
        } finally {
            // Hide loading state
            submitProgress.setVisibility(View.GONE);
            buttonSubmitComment.setEnabled(true);
        }
    }

    /**
     * Generate a unique ID for a new comment
     */
    private int generateCommentId() {
        try {
            List<CommentData> allComments = commentService.getAllComments();

            if (allComments.isEmpty()) {
                return 300000; // Start from a high number to avoid conflicts
            } else {
                // Find the max ID and add 1
                int maxId = allComments.stream()
                        .mapToInt(CommentData::getId)
                        .max()
                        .orElse(300000);
                return maxId + 1;
            }
        } catch (Exception e) {
            // Fallback to a timestamp-based ID in case of errors
            Log.e(TAG, "Error generating comment ID", e);
            return (int) (System.currentTimeMillis() % 1000000000);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
/**
 * Activity for displaying feedback details and enabling comment submission.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Toolbar setup with back navigation</li>
 *   <li>Retrieving feedback details from Intent extras</li>
 *   <li>Displaying feedback content, user info, and timestamp</li>
 *   <li>Loading existing comments and showing them in a RecyclerView</li>
 *   <li>Submitting new comments via CommentService with validation and feedback</li>
 *   <li>Generating unique IDs for new comments</li>
 * </ul>
 *
 * @author Zhihao Li (u7985777)
 */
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

public class FeedbackDetailActivity extends AppCompatActivity {

    private static final String TAG = "FeedbackDetailActivity";

    // Intent extra keys for feedback details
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

    // Data and services
    private int feedbackId;
    private List<CommentData> commentList;
    private CommentService commentService;
    private SimpleDateFormat dateFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback_detail);

        // Initialize the comment service and date formatter
        commentService = new CommentService(this);
        dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

        // Set up toolbar with up-navigation
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            // Enable the back button in the toolbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Bind all UI views by their IDs
        textFeedbackContent = findViewById(R.id.textFeedbackContent);
        textUserInfo        = findViewById(R.id.textUserInfo);
        textTimestamp       = findViewById(R.id.textTimestamp);
        editTextComment     = findViewById(R.id.editTextComment);
        buttonSubmitComment = findViewById(R.id.buttonSubmitComment);
        recyclerViewComments= findViewById(R.id.recyclerViewComments);
        progressBar         = findViewById(R.id.progressBar);
        submitProgress      = findViewById(R.id.submitProgress);
        textNoComments      = findViewById(R.id.textNoComments);

        // Prepare the comment list and its adapter
        commentList = new ArrayList<>();
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerViewComments.setLayoutManager(layoutManager);
        commentAdapter = new CommentAdapter(this, commentList);
        recyclerViewComments.setAdapter(commentAdapter);
        recyclerViewComments.addItemDecoration(
                new DividerItemDecoration(this, LinearLayoutManager.VERTICAL)
        );

        // Retrieve feedback details from the launching Intent
        if (getIntent() != null) {
            feedbackId      = getIntent().getIntExtra(EXTRA_FEEDBACK_ID, -1);
            String content  = getIntent().getStringExtra(EXTRA_FEEDBACK_CONTENT);
            int userId      = getIntent().getIntExtra(EXTRA_FEEDBACK_USER_ID, 0);
            long timestamp  = getIntent().getLongExtra(EXTRA_FEEDBACK_TIMESTAMP, 0);
            String regName  = getIntent().getStringExtra(EXTRA_REGULATION_NAME);

            if (feedbackId != -1) {
                // Display feedback details and set toolbar title
                displayFeedbackDetails(feedbackId, content, userId, timestamp);
                if (getSupportActionBar() != null && regName != null) {
                    getSupportActionBar().setTitle("Feedback on " + regName);
                }
                // Load existing comments for this feedback
                loadCommentsForFeedback(feedbackId);
            } else {
                // Handle invalid feedback ID case
                Log.d(TAG, "Error: Invalid feedback ID");
                Toast.makeText(this, "Error: Invalid feedback ID", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            // Handle missing Intent case
            Log.d(TAG, "Error: Feedback details not found");
            Toast.makeText(this, "Error: Feedback details not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Set up listener for the submit comment button
        buttonSubmitComment.setOnClickListener(v -> {
            String comment = editTextComment.getText().toString().trim();
            if (!TextUtils.isEmpty(comment)) {
                submitComment(comment);
                // Clear the input field after submission
                editTextComment.setText("");
            } else {
                // Prompt user to enter text if empty
                Log.d(TAG, "Prompt: Please enter your comment");
                Toast.makeText(this, "Please enter your comment", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Display the feedback content, user info, and formatted timestamp.
     */
    private void displayFeedbackDetails(int id, String content, int userId, long timestampMillis) {
        textFeedbackContent.setText(content);
        textUserInfo.setText("User #" + userId);
        if (timestampMillis > 0) {
            // Format and display the timestamp
            Date date = new Date(timestampMillis);
            textTimestamp.setText(dateFormat.format(date));
        } else {
            textTimestamp.setText("Unknown date");
        }
    }

    /**
     * Load, filter, sort, and display comments related to the given feedback ID.
     */
    private void loadCommentsForFeedback(int feedbackId) {
        // Show loading indicator
        progressBar.setVisibility(View.VISIBLE);
        textNoComments.setVisibility(View.GONE);

        // Clear and refresh the comment list
        commentList.clear();
        commentAdapter.notifyDataSetChanged();

        try {
            // Fetch all comments and filter by feedback ID
            List<CommentData> allComments = commentService.getAllComments();
            List<CommentData> filtered = allComments.stream()
                    .filter(c -> c.getFeedbackID() == feedbackId)
                    .sorted(Comparator.comparing(CommentData::getTimestamp))
                    .collect(Collectors.toList());

            // Hide loading state
            progressBar.setVisibility(View.GONE);

            if (!filtered.isEmpty()) {
                // Display filtered comments
                commentList.addAll(filtered);
                commentAdapter.notifyDataSetChanged();
                textNoComments.setVisibility(View.GONE);
            } else {
                // Show message when no comments are available
                textNoComments.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            // Handle and report errors during loading
            progressBar.setVisibility(View.GONE);
            Log.e(TAG, "Error loading comments", e);
            Toast.makeText(this, "Error loading comments", Toast.LENGTH_SHORT).show();
            textNoComments.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Create and submit a new comment, updating the UI and handling errors.
     */
    private void submitComment(String content) {
        // Show submission progress and disable button
        submitProgress.setVisibility(View.VISIBLE);
        buttonSubmitComment.setEnabled(false);

        try {
            int userId    = 1;  // Placeholder for current user ID
            int commentId = generateCommentId();

            // Build a new CommentData object
            CommentData newComment = new CommentData(
                    commentId,
                    feedbackId,
                    content,
                    new Timestamp(new Date()),
                    userId
            );

            // Add the comment via service
            commentService.addComment(newComment);

            // Update the list and scroll to the new item
            commentList.add(newComment);
            commentAdapter.notifyItemInserted(commentList.size() - 1);
            recyclerViewComments.scrollToPosition(commentList.size() - 1);

            // Provide user feedback on success
            Log.d(TAG, "Success: Comment submitted successfully");
            Toast.makeText(this, "Comment submitted successfully", Toast.LENGTH_SHORT).show();
            textNoComments.setVisibility(View.GONE);

        } catch (Exception e) {
            // Handle errors during submission
            Log.e(TAG, "Error submitting comment", e);
            Toast.makeText(this, "Error submitting comment", Toast.LENGTH_SHORT).show();
        } finally {
            // Restore UI state
            submitProgress.setVisibility(View.GONE);
            buttonSubmitComment.setEnabled(true);
        }
    }

    /**
     * Generate a unique ID for a new comment to avoid conflicts.
     */
    private int generateCommentId() {
        try {
            List<CommentData> all = commentService.getAllComments();
            if (all.isEmpty()) {
                return 300000; // Starting base ID
            } else {
                // Increment the highest existing ID
                int max = all.stream().mapToInt(CommentData::getId).max().orElse(300000);
                return max + 1;
            }
        } catch (Exception e) {
            // Fallback to a time-based ID if needed
            Log.e(TAG, "Error generating comment ID", e);
            return (int) (System.currentTimeMillis() % 1000000000);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Handle toolbar up-navigation by invoking back press
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}

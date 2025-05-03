package com.example.myapp.view.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.view.activity.FeedbackDetailActivity;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Adapter for displaying feedback items in a RecyclerView.
 */
public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.FeedbackViewHolder> {

    private static final String TAG = "FeedbackAdapter";
    private final Context context;
    private final List<FeedbackData1> feedbackList;
    private final SimpleDateFormat dateFormat;
    // Map to track liked state for each feedback
    private final Map<Integer, Boolean> likedStates = new HashMap<>();

    public FeedbackAdapter(Context context, List<FeedbackData1> feedbackList) {
        this.context = context;
        this.feedbackList = feedbackList;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

        // Initialize all likes to false by default
        for (FeedbackData1 feedback : feedbackList) {
            likedStates.put(feedback.getId(), false);
        }

        // Load actual like states from Firebase
        loadLikeStates();
    }

    /**
     * Load current like states from Firebase
     */
    private void loadLikeStates() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        for (FeedbackData1 feedback : feedbackList) {
            int feedbackId = feedback.getId();
            String docId = String.valueOf(feedbackId);

            db.collection("feedbackT")
                    .document(docId)
                    .get()
                    .addOnSuccessListener(document -> {
                        if (document.exists()) {
                            // Check if the document has a likes field
                            Object likesObj = document.get("likes");
                            boolean hasLikes = false;

                            if (likesObj instanceof Long) {
                                hasLikes = ((Long) likesObj) > 0;
                            } else if (likesObj instanceof Integer) {
                                hasLikes = ((Integer) likesObj) > 0;
                            } else if (likesObj instanceof Boolean) {
                                hasLikes = (Boolean) likesObj;
                            }

                            // Update our local state
                            likedStates.put(feedbackId, hasLikes);

                            // Find the position and update the item
                            int position = getPositionForFeedbackId(feedbackId);
                            if (position != -1) {
                                notifyItemChanged(position);
                            }

                            Log.d(TAG, "Loaded like state for feedback " + feedbackId + ": " + hasLikes);
                        }
                    })
                    .addOnFailureListener(e ->
                            Log.e(TAG, "Error loading like state for feedback " + feedbackId, e)
                    );
        }
    }

    /**
     * Helper method to find position by feedback ID
     */
    private int getPositionForFeedbackId(int feedbackId) {
        for (int i = 0; i < feedbackList.size(); i++) {
            if (feedbackList.get(i).getId() == feedbackId) {
                return i;
            }
        }
        return -1;
    }

    @NonNull
    @Override
    public FeedbackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_feedback, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbackViewHolder holder, int position) {
        FeedbackData1 feedback = feedbackList.get(position);
        final int feedbackId = feedback.getId();

        // Set feedback content
        holder.textContent.setText(feedback.getContent());

        // Set the timestamp
        if (feedback.getTimestamp() != null) {
            Date date = feedback.getTimestamp().toDate();
            holder.textTimestamp.setText(dateFormat.format(date));
        } else {
            holder.textTimestamp.setText("Unknown date");
        }

        // Set the user ID (in a real app, you would display the username instead)
        holder.textUser.setText("User #" + feedback.getUserID());

        // Check if this feedback is liked and set the appropriate icon
        boolean isLiked = likedStates.containsKey(feedbackId) && likedStates.get(feedbackId);

        // Update the like button icon
        updateLikeButtonState(holder.buttonLike, isLiked);

        // Add click listener to the entire item view for navigation
        holder.itemView.setOnClickListener(v -> {
            // Navigate to feedback detail page
            Intent intent = new Intent(context, FeedbackDetailActivity.class);

            // Pass feedback data to the detail activity
            intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_ID, feedback.getId());
            intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_CONTENT, feedback.getContent());
            intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_USER_ID, feedback.getUserID());

            // Pass timestamp if available
            if (feedback.getTimestamp() != null) {
                intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_TIMESTAMP,
                        feedback.getTimestamp().toDate().getTime());
            }

            // You might also want to pass the regulation name if available
            // intent.putExtra(FeedbackDetailActivity.EXTRA_REGULATION_NAME, "Regulation Name");

            // Start the activity
            context.startActivity(intent);
        });

        // Set up like button click listener
        holder.buttonLike.setOnClickListener(v -> {
            // Get the CURRENT liked state directly from our map
            boolean currentLikeState = likedStates.containsKey(feedbackId) ?
                    likedStates.get(feedbackId) : false;

            // Toggle like state - explicitly flip the current state
            toggleLike(holder, feedbackId, currentLikeState);
        });
    }

    /**
     * Update the like button's visual state
     */
    private void updateLikeButtonState(ImageButton button, boolean isLiked) {
        button.setImageResource(isLiked ?
                R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
    }

    /**
     * Toggle like state for a feedback
     */
    private void toggleLike(FeedbackViewHolder holder, int feedbackId, boolean currentLikedState) {
        // Toggle to new state (opposite of current)
        boolean newLikedState = !currentLikedState;

        Log.d(TAG, "Toggling like for feedback " + feedbackId +
                " from " + currentLikedState + " to " + newLikedState);

        // Update UI immediately for better user experience
        updateLikeButtonState(holder.buttonLike, newLikedState);

        // Show a temporary message
        Toast.makeText(context,
                newLikedState ? "Liking..." : "Unliking...",
                Toast.LENGTH_SHORT).show();

        // Create reference to the feedback document
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference feedbackRef = db.collection("feedbackT").document(String.valueOf(feedbackId));

        // Prepare to update the likes field in Firebase
        Map<String, Object> updates = new HashMap<>();
        updates.put("likes", newLikedState ? 1 : 0);  // Use 1 for liked, 0 for unliked

        // Update in Firestore
        feedbackRef.update(updates)
                .addOnSuccessListener(aVoid -> {
                    // Update our local state
                    likedStates.put(feedbackId, newLikedState);

                    // Show success message
                    Toast.makeText(context,
                            newLikedState ? "Liked feedback!" : "Unliked feedback",
                            Toast.LENGTH_SHORT).show();

                    Log.d(TAG, "Successfully " + (newLikedState ? "liked" : "unliked") +
                            " feedback " + feedbackId);
                })
                .addOnFailureListener(e -> {
                    // Revert UI change on failure
                    updateLikeButtonState(holder.buttonLike, currentLikedState);
                    likedStates.put(feedbackId, currentLikedState); // Revert state in map

                    // Show error message
                    Toast.makeText(context,
                            "Failed to " + (newLikedState ? "like" : "unlike") + " feedback",
                            Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error updating likes", e);
                });
    }

    @Override
    public int getItemCount() {
        return feedbackList != null ? feedbackList.size() : 0;
    }

    /**
     * ViewHolder for feedback items
     */
    static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView textContent;
        TextView textTimestamp;
        TextView textUser;
        ImageButton buttonLike;

        public FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            textContent = itemView.findViewById(R.id.textFeedbackContent);
            textTimestamp = itemView.findViewById(R.id.textTimestamp);
            textUser = itemView.findViewById(R.id.textUser);
            buttonLike = itemView.findViewById(R.id.buttonLike);
        }
    }

    /**
     * Clear all feedback data and like states (useful when reloading data)
     */
    public void clearData() {
        feedbackList.clear();
        likedStates.clear();
        notifyDataSetChanged();
    }

    /**
     * Update the adapter with new data
     */
    public void updateData(List<FeedbackData1> newData) {
        feedbackList.clear();
        feedbackList.addAll(newData);

        // Initialize all likes to false
        for (FeedbackData1 feedback : newData) {
            likedStates.put(feedback.getId(), false);
        }

        // Then load actual states from Firebase
        loadLikeStates();

        notifyDataSetChanged();
    }
}
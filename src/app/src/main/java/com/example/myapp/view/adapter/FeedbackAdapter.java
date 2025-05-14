package com.example.myapp.view.adapter;

import android.content.Context;
import android.content.SharedPreferences;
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
import com.example.myapp.model.UserData;
import com.example.myapp.service.AuthService;
import com.example.myapp.service.UserService;
import com.example.myapp.view.activity.Admin_Profile_activity;
import com.example.myapp.view.activity.FeedbackDetailActivity;
import com.example.myapp.view.activity.PrivateProfileActivity;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying feedback items in a RecyclerView.
 *
 * Persists like state and like count locally in SharedPreferences.
 * On each bind, reads the saved state and count, updates the UI,
 * and on button click toggles the state, writes back immediately,
 * and optionally syncs the new count to Firestore.
 */
public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.FeedbackViewHolder> {

    private static final String TAG = "FeedbackAdapter";

    // Name of the SharedPreferences file
    private static final String PREFS_NAME = "feedback_likes";

    // Prefix for the key storing whether a given feedback item is liked
    private static final String KEY_STATE_PREFIX = "liked_";

    // Prefix for the key storing the like count of a given feedback item
    private static final String KEY_COUNT_PREFIX = "count_";

    private final Context context;
    private final List<FeedbackData1> feedbackList;
    private final SimpleDateFormat dateFormat;

    private final UserService userService;

    public FeedbackAdapter(Context context, List<FeedbackData1> feedbackList) {
        this.context = context;
        this.feedbackList = feedbackList;
        // Display timestamps in "MMM dd, yyyy HH:mm" format
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        this.userService  = UserService.getInstance(context);
    }

    @NonNull
    @Override
    public FeedbackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item_feedback layout
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_feedback, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbackViewHolder holder, int position) {
        FeedbackData1 fb = feedbackList.get(position);
        int feedbackId = fb.getId();

        // 1) Bind content and timestamp
        holder.textContent.setText(fb.getContent());
        if (fb.getTimestamp() != null) {
            Date date = fb.getTimestamp().toDate();
            holder.textTimestamp.setText(dateFormat.format(date));
        } else {
            holder.textTimestamp.setText("Unknown date");
        }

        // 2) Bind user ID
        userService.getUserProfile(fb.getUserID(),
                user -> {

                    String label = user.getName() + "#" + fb.getUserID();
                    holder.textUser.setText(label);
                    holder.textUser.setClickable(true);
                },
                e -> {
                    String label = "Unknown #" + fb.getUserID();
                    holder.textUser.setText(label);
                });

        holder.textUser.setClickable(true);
        holder.textUser.setOnClickListener(v -> {
            userService.getUserProfile(
                    fb.getUserID(),
                    new OnSuccessListener<UserData>() {
                        @Override
                        public void onSuccess(UserData user) {
                            if (user.isProfileIsPrivate()) {
                                Intent it = new Intent(context, PrivateProfileActivity.class);
                                context.startActivity(it);
                            } else {
                                Intent it = new Intent(context, Admin_Profile_activity.class);
                                it.putExtra("user_id", user.getId());
                                context.startActivity(it);
                            }
                        }
                    },
                    new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(context,
                                    "Cannot load profile: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        });

        // 3) Read like state and count from SharedPreferences
        SharedPreferences prefs = context
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String keyState = KEY_STATE_PREFIX + feedbackId;
        String keyCount = KEY_COUNT_PREFIX + feedbackId;
        boolean isLiked = prefs.getBoolean(keyState, false);
        int likeCount = prefs.getInt(keyCount, 0);

        // Update UI: count text and heart icon
        holder.textLikeCount.setText(String.valueOf(likeCount));
        updateLikeButtonState(holder.buttonLike, isLiked);

        // 4) Navigate to detail on item click
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, FeedbackDetailActivity.class);
            intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_ID, feedbackId);
            intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_CONTENT, fb.getContent());
            intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_USER_ID, fb.getUserID());
            if (fb.getTimestamp() != null) {
                intent.putExtra(
                        FeedbackDetailActivity.EXTRA_FEEDBACK_TIMESTAMP,
                        fb.getTimestamp().toDate().getTime()
                );
            }
            context.startActivity(intent);
        });

        // 5) Toggle like on button click
        holder.buttonLike.setOnClickListener(v -> {
            // Re-read current state/count to avoid stale values
            boolean currentLiked = prefs.getBoolean(keyState, false);
            int currentCount    = prefs.getInt(keyCount, 0);

            boolean newLiked = !currentLiked;
            int newCount     = currentCount + (newLiked ? 1 : -1);

            // Immediately update UI for responsiveness
            holder.textLikeCount.setText(String.valueOf(newCount));
            updateLikeButtonState(holder.buttonLike, newLiked);
            Toast.makeText(context,
                    newLiked ? "Liked" : "Unliked",
                    Toast.LENGTH_SHORT).show();

            // Persist new state and count locally
            prefs.edit()
                    .putBoolean(keyState, newLiked)
                    .putInt(keyCount, newCount)
                    .apply();

        });
    }

    @Override
    public int getItemCount() {
        return feedbackList.size();
    }

    /**
     * Helper method to set the correct heart icon based on liked state.
     */
    private void updateLikeButtonState(ImageButton button, boolean isLiked) {
        button.setImageResource(isLiked
                ? R.drawable.ic_favorite_filled
                : R.drawable.ic_favorite_border);
    }

    /**
     * ViewHolder holds references to the views for each feedback item,
     * including a TextView for the like count.
     */
    public static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView textContent;
        TextView textTimestamp;
        TextView textUser;
        TextView textLikeCount;
        ImageButton buttonLike;

        public FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            textContent   = itemView.findViewById(R.id.textFeedbackContent);
            textTimestamp = itemView.findViewById(R.id.textTimestamp);
            textUser      = itemView.findViewById(R.id.textUser);
            textLikeCount = itemView.findViewById(R.id.textLikeCount);
            buttonLike    = itemView.findViewById(R.id.buttonLike);
        }
    }

    public void setData(List<FeedbackData1> list) {
        this.feedbackList.clear();
        this.feedbackList.addAll(list);
        notifyDataSetChanged();
    }
}

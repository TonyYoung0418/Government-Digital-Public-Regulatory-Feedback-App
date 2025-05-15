/**
 * Adapter for displaying feedback items in a RecyclerView.
 *
 * <p>This adapter handles:
 * <ul>
 *   <li>Binding feedback content, timestamps, and user labels</li>
 *   <li>Persisting like/unlike state and counts in SharedPreferences</li>
 *   <li>Handling navigation to feedback details and user profiles</li>
 *   <li>Asynchronously loading user profile data for display and click handling</li>
 * </ul>
 *
 * @author Chengxu Yang u7954427
 */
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


public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.FeedbackViewHolder> {

    // Prefixes and file name for storing like state and counts locally
    private static final String TAG               = "FeedbackAdapter";
    private static final String PREFS_NAME        = "feedback_likes";
    private static final String KEY_STATE_PREFIX  = "liked_";
    private static final String KEY_COUNT_PREFIX  = "count_";

    private final Context context;                  // Context for inflating layouts and toasts
    private final List<FeedbackData1> feedbackList;// Data source for feedback items
    private final SimpleDateFormat dateFormat;      // Formatter for timestamps
    private final UserService userService;          // Service for fetching user profiles

    /**
     * Constructor: initializes adapter with context and list of FeedbackData1.
     * @param context application context
     * @param feedbackList list of feedback entries to display
     */
    public FeedbackAdapter(Context context, List<FeedbackData1> feedbackList) {
        this.context      = context;
        this.feedbackList = feedbackList;
        this.dateFormat   = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        this.userService  = UserService.getInstance(context);
    }

    @NonNull
    @Override
    public FeedbackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the feedback item layout and create ViewHolder
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_feedback, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbackViewHolder holder, int position) {
        FeedbackData1 fb = feedbackList.get(position);
        int feedbackId = fb.getId();

        // 1) Bind content and formatted timestamp
        holder.textContent.setText(fb.getContent());
        if (fb.getTimestamp() != null) {
            Date date = fb.getTimestamp().toDate();
            holder.textTimestamp.setText(dateFormat.format(date));
        } else {
            holder.textTimestamp.setText("Unknown date");
        }

        // 2) Load and bind user name asynchronously
        userService.getUserProfile(fb.getUserID(),
                new OnSuccessListener<UserData>() {
                    @Override
                    public void onSuccess(UserData user) {
                        String label = user.getName() + "#" + fb.getUserID();
                        holder.textUser.setText(label);
                    }
                },
                new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        holder.textUser.setText("Unknown #" + fb.getUserID());
                    }
                }
        );

        // 3) Read persisted like state and count from SharedPreferences
        SharedPreferences prefs = context
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String keyState = KEY_STATE_PREFIX + feedbackId;
        String keyCount = KEY_COUNT_PREFIX + feedbackId;
        boolean isLiked = prefs.getBoolean(keyState, false);
        int likeCount   = prefs.getInt(keyCount, 0);

        // Update like UI elements
        holder.textLikeCount.setText(String.valueOf(likeCount));
        updateLikeButtonState(holder.buttonLike, isLiked);

        // 4) Handle click on entire item to open feedback detail screen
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

        // 5) Toggle like/unlike state on button click
        holder.buttonLike.setOnClickListener(v -> {
            // Re-read persisted values for accuracy
            boolean currentLiked = prefs.getBoolean(keyState, false);
            int currentCount     = prefs.getInt(keyCount, 0);

            boolean newLiked = !currentLiked;
            int newCount     = currentCount + (newLiked ? 1 : -1);

            // Update UI immediately
            holder.textLikeCount.setText(String.valueOf(newCount));
            updateLikeButtonState(holder.buttonLike, newLiked);
            Toast.makeText(context,
                    newLiked ? "Liked" : "Unliked",
                    Toast.LENGTH_SHORT).show();

            // Persist new state and count
            prefs.edit()
                    .putBoolean(keyState, newLiked)
                    .putInt(keyCount, newCount)
                    .apply();
        });

        // 6) Handle click on user label to open appropriate profile
        holder.textUser.setOnClickListener(v -> {
            userService.getUserProfile(
                    fb.getUserID(),
                    new OnSuccessListener<UserData>() {
                        @Override
                        public void onSuccess(UserData user) {
                            if (user.isProfileIsPrivate()) {
                                context.startActivity(
                                        new Intent(context, PrivateProfileActivity.class)
                                );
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
    }

    @Override
    public int getItemCount() {
        // Number of feedback items
        return feedbackList.size();
    }

    /**
     * Helper to update the heart icon drawable based on liked state.
     * @param button  the ImageButton to update
     * @param isLiked true if currently liked
     */
    private void updateLikeButtonState(ImageButton button, boolean isLiked) {
        button.setImageResource(isLiked
                ? R.drawable.ic_favorite_filled
                : R.drawable.ic_favorite_border);
    }

    /**
     * ViewHolder for feedback items, caching view references.
     */
    public static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView textContent;    // displays the feedback text
        TextView textTimestamp;  // displays the formatted timestamp
        TextView textUser;       // displays the user label
        TextView textLikeCount;  // displays the number of likes
        ImageButton buttonLike;  // toggles like/unlike state

        public FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            textContent   = itemView.findViewById(R.id.textFeedbackContent);
            textTimestamp = itemView.findViewById(R.id.textTimestamp);
            textUser      = itemView.findViewById(R.id.textUser);
            textLikeCount = itemView.findViewById(R.id.textLikeCount);
            buttonLike    = itemView.findViewById(R.id.buttonLike);
        }
    }

    /**
     * Update the adapter's data set and refresh the view.
     * @param list new list of feedback items
     */
    public void setData(List<FeedbackData1> list) {
        feedbackList.clear();
        feedbackList.addAll(list);
        notifyDataSetChanged();
    }
}

/**
 * Adapter for displaying comment items in a RecyclerView.
 *
 * <p>This adapter handles:
 * <ul>
 *   <li>Inflating the comment item layout for each entry</li>
 *   <li>Binding CommentData fields (content, timestamp, user ID) to the UI</li>
 *   <li>Formatting timestamps using SimpleDateFormat</li>
 * </ul>
 *
 * @author Zhihao Li (u7985777)
 */
package com.example.myapp.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.CommentData;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private static final String TAG = "CommentAdapter";

    private final Context context;                // Context for LayoutInflater
    private final List<CommentData> commentList;  // Data source for comments
    private final SimpleDateFormat dateFormat;    // Formatter for displaying dates

    /**
     * Constructor: initializes context, list, and date formatter.
     * @param context the current context
     * @param commentList list of CommentData to display
     */
    public CommentAdapter(Context context, List<CommentData> commentList) {
        this.context = context;
        this.commentList = commentList;
        // Set up date format for timestamps (e.g., "Jan 01, 2021 12:34")
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item_comment layout for each comment entry
        View view = LayoutInflater.from(context).inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        CommentData comment = commentList.get(position);

        // Bind the comment text content to the TextView
        holder.textContent.setText(comment.getContent());

        // Format and bind the timestamp, or show fallback text
        if (comment.getTimestamp() != null) {
            Date date = comment.getTimestamp().toDate();
            holder.textTimestamp.setText(dateFormat.format(date));
        } else {
            holder.textTimestamp.setText("Unknown date");
        }

        // Display the user ID associated with this comment
        holder.textUser.setText("User #" + comment.getUserID());
    }

    @Override
    public int getItemCount() {
        // Return the number of comments, or zero if list is null
        return commentList != null ? commentList.size() : 0;
    }

    /**
     * ViewHolder for comment items, holding references to the UI components.
     */
    static class CommentViewHolder extends RecyclerView.ViewHolder {
        TextView textContent;    // Displays the comment text
        TextView textTimestamp;  // Displays the formatted timestamp
        TextView textUser;       // Displays the user ID

        CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            // Find views by their IDs
            textContent   = itemView.findViewById(R.id.textCommentContent);
            textTimestamp = itemView.findViewById(R.id.textTimestamp);
            textUser      = itemView.findViewById(R.id.textUser);
        }
    }
}

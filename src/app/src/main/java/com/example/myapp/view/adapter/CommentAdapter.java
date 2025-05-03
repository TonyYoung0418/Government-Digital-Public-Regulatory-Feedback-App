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

/**
 * Adapter for displaying comment items in a RecyclerView.
 */
public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private static final String TAG = "CommentAdapter";
    private final Context context;
    private final List<CommentData> commentList;
    private final SimpleDateFormat dateFormat;

    public CommentAdapter(Context context, List<CommentData> commentList) {
        this.context = context;
        this.commentList = commentList;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        CommentData comment = commentList.get(position);

        // Set comment content
        holder.textContent.setText(comment.getContent());

        // Set the timestamp
        if (comment.getTimestamp() != null) {
            Date date = comment.getTimestamp().toDate();
            holder.textTimestamp.setText(dateFormat.format(date));
        } else {
            holder.textTimestamp.setText("Unknown date");
        }

        // Set the user ID (in a real app, you would display the username instead)
        holder.textUser.setText("User #" + comment.getUserID());
    }

    @Override
    public int getItemCount() {
        return commentList != null ? commentList.size() : 0;
    }

    /**
     * ViewHolder for comment items
     */
    static class CommentViewHolder extends RecyclerView.ViewHolder {
        TextView textContent;
        TextView textTimestamp;
        TextView textUser;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            textContent = itemView.findViewById(R.id.textCommentContent);
            textTimestamp = itemView.findViewById(R.id.textTimestamp);
            textUser = itemView.findViewById(R.id.textUser);
        }
    }
}
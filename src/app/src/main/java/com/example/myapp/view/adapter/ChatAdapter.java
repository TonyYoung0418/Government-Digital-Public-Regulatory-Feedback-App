package com.example.myapp.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.data.local.ChatMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying chat messages in a RecyclerView, differentiating
 * between messages from the user and responses from the AI.
 *
 * <p>This adapter handles:
 * <ul>
 *   <li>Maintaining an internal list of ChatMessage objects</li>
 *   <li>Determining the view type based on whether a message is from the user or AI</li>
 *   <li>Inflating the appropriate layout for each message type</li>
 *   <li>Binding the message text to the TextView in each ViewHolder</li>
 * </ul>
 *
 * @author Zhihao Li (u7985777)
 */
public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    // Constants to distinguish message origin types
    private static final int TYPE_USER = 0, TYPE_AI = 1;
    // Internal data list of chat messages
    private final List<ChatMessage> data = new ArrayList<>();

    /**
     * Replace the current list of messages and refresh the view.
     * @param list the new list of ChatMessage items
     */
    public void submitList(List<ChatMessage> list) {
        data.clear();
        data.addAll(list);
        notifyDataSetChanged();  // notify RecyclerView to rebind all items
    }

    @Override
    public int getItemViewType(int pos) {
        // Return appropriate view type depending on message origin
        return data.get(pos).fromUser ? TYPE_USER : TYPE_AI;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflate the correct layout based on view type
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_USER) {
            View v = inf.inflate(R.layout.item_chat_message, parent, false);
            return new UserVH(v);
        } else {
            View v = inf.inflate(R.layout.item_chat_message_ai, parent, false);
            return new AiVH(v);
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int pos) {
        // Bind the message text to the holder's TextView
        ((BaseVH)holder).bind(data.get(pos).text);
    }

    @Override
    public int getItemCount() {
        // Return the number of messages
        return data.size();
    }

    /**
     * Base ViewHolder that holds a reference to the message TextView
     * and provides a bind method to set its text.
     */
    static abstract class BaseVH extends RecyclerView.ViewHolder {
        TextView tv;
        BaseVH(View v) {
            super(v);
            tv = v.findViewById(R.id.textMessage);
        }
        void bind(String txt) {
            tv.setText(txt);
        }
    }

    /** ViewHolder for user messages. */
    static class UserVH extends BaseVH {
        UserVH(View v) { super(v); }
    }

    /** ViewHolder for AI messages. */
    static class AiVH extends BaseVH {
        AiVH(View v) { super(v); }
    }
}

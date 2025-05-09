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

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_USER = 0, TYPE_AI = 1;
    private final List<ChatMessage> data = new ArrayList<>();

    public void submitList(List<ChatMessage> list) {
        data.clear();
        data.addAll(list);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int pos) {
        return data.get(pos).fromUser ? TYPE_USER : TYPE_AI;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup p, int viewType) {
        LayoutInflater inf = LayoutInflater.from(p.getContext());
        if (viewType == TYPE_USER) {
            View v = inf.inflate(R.layout.item_chat_message, p, false);
            return new UserVH(v);
        } else {
            View v = inf.inflate(R.layout.item_chat_message_ai, p, false);
            return new AiVH(v);
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder h, int pos) {
        ((BaseVH)h).bind(data.get(pos).text);
    }

    @Override public int getItemCount() { return data.size(); }

    static abstract class BaseVH extends RecyclerView.ViewHolder {
        TextView tv;
        BaseVH(View v) { super(v); tv=v.findViewById(R.id.textMessage); }
        void bind(String txt) { tv.setText(txt); }
    }
    static class UserVH extends BaseVH { UserVH(View v){ super(v);} }
    static class AiVH   extends BaseVH { AiVH(View v){ super(v);}   }
}

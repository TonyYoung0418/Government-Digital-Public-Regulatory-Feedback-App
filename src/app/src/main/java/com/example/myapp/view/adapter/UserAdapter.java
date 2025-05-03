package com.example.myapp.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.UserData;

import java.util.List;

import com.google.android.material.imageview.ShapeableImageView;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<UserData> userList;
    private OnUserClickListener listener;

    // Profile picture set
    private final int[] profileImages = {
            R.drawable.prof1,
            R.drawable.prof2,
            R.drawable.prof3,
            R.drawable.prof4,
            R.drawable.prof5,
            R.drawable.prof6
    };

    public UserAdapter(List<UserData> userList, OnUserClickListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserData user = userList.get(position);

        holder.userId.setText("ID: " + user.getId());
        holder.name.setText(user.getName());
        holder.email.setText("Email: " + user.getEmail());

        // Assign a profile image consistently based on position
        int imageIndex = position % profileImages.length;
        int imageResId = profileImages[imageIndex];

        holder.imageProfile.setImageResource(profileImages[imageIndex]);
        user.setProfileImageId(imageResId);

        // Handle click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUserClick(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public void updateData(List<UserData> newUserList) {
        this.userList = newUserList;
        notifyDataSetChanged();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView imageProfile;
        TextView userId, name, email;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            userId = itemView.findViewById(R.id.textUserId);
            name = itemView.findViewById(R.id.textUserName);
            email = itemView.findViewById(R.id.textUserEmail);
            imageProfile = itemView.findViewById(R.id.imageProfile);
        }
    }

    public interface OnUserClickListener {
        void onUserClick(UserData user);
    }
}

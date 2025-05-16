package com.example.myapp.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.UserData;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

/**
 * RecyclerView Adapter for displaying a list of users with profile images.
 *
 * <p>This adapter handles:
 * <ul>
 *   <li>Binding UserData fields (ID, name, email) to item views</li>
 *   <li>Assigning a profile image resource consistently based on position</li>
 *   <li>Updating the UserData object with the selected profile image ID</li>
 *   <li>Handling item click events via an OnUserClickListener callback</li>
 * </ul>
 *
 * @author  Yixiao Zhao u8022117
 */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    // Data source for the adapter
    private List<UserData> userList;
    // Listener for handling user item clicks
    private OnUserClickListener listener;

    // Array of drawable resources for profile images
    private final int[] profileImages = {
            R.drawable.prof1,
            R.drawable.prof2,
            R.drawable.prof3,
            R.drawable.prof4,
            R.drawable.prof5,
            R.drawable.prof6
    };

    /**
     * Constructor: initializes adapter with a list of users and a click listener.
     *
     * @param userList list of UserData objects to display
     * @param listener callback invoked when a user item is clicked
     */
    public UserAdapter(List<UserData> userList, OnUserClickListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item_user layout for each list item
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserData user = userList.get(position);

        // Bind user ID, name, and email to the respective TextViews
        holder.userId.setText("ID: " + user.getId());
        holder.name.setText(user.getName());
        holder.email.setText("Email: " + user.getEmail());

        // Select a profile image resource based on user ID to index the image array
        int imageIndex = Math.abs(user.getId()) % profileImages.length;
        int imageResId = profileImages[imageIndex];

        // Set the image resource and update the UserData object
        holder.imageProfile.setImageResource(imageResId);
        user.setProfileImageId(imageResId);

        // Handle click events by delegating to the listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUserClick(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        // Return the total number of users in the list
        return userList.size();
    }

    /**
     * Replace the adapter's data set with a new list of users and refresh the view.
     *
     * @param newUserList updated list of UserData objects
     */
    public void updateData(List<UserData> newUserList) {
        this.userList = newUserList;
        notifyDataSetChanged();
    }

    /**
     * ViewHolder class for caching references to item view components.
     */
    static class UserViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView imageProfile;  // Profile picture view
        TextView userId;                  // TextView for displaying the user ID
        TextView name;                    // TextView for displaying the user name
        TextView email;                   // TextView for displaying the user email

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            userId       = itemView.findViewById(R.id.textUserId);
            name         = itemView.findViewById(R.id.textUserName);
            email        = itemView.findViewById(R.id.textUserEmail);
            imageProfile = itemView.findViewById(R.id.imageProfile);
        }
    }

    /**
     * Listener interface for user item click events.
     */
    public interface OnUserClickListener {
        /**
         * Called when a user item is clicked.
         *
         * @param user the UserData object associated with the clicked item
         */
        void onUserClick(UserData user);
    }
}

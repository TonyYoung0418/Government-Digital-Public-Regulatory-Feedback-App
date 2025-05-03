package com.example.myapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.UserData;
import com.example.myapp.service.UserService;
import com.example.myapp.view.adapter.UserAdapter;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.ArrayList;
import java.util.List;

public class UserSearchActivity extends AppCompatActivity implements UserAdapter.OnUserClickListener {

    private EditText editTextSearch;
    private Button buttonClear;
    private TextView textViewHint;
    private RecyclerView recyclerViewUsers;
    private UserAdapter userAdapter;
    private List<UserData> fullUserList = new ArrayList<>();
    private UserService userService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_search);

        // Initialize views from layout.
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);
        textViewHint = findViewById(R.id.textViewHint);
        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Search User by ID");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Set RecyclerView layout and adapter.
        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(fullUserList, this);
        recyclerViewUsers.setAdapter(userAdapter);

        // Initialize UserService.
        userService = UserService.getInstance(this);

        // Load all users from Firestore.
        loadUsers();

        // Add text watcher to implement dynamic search/filter.
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No action needed here.
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Show or hide clear button.
                buttonClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);

                // If nothing is typed, reset to full list.
                if (s.length() == 0) {
                    userAdapter.updateData(fullUserList);
                    textViewHint.setVisibility(View.GONE);
                    recyclerViewUsers.setVisibility(View.VISIBLE);
                } else {
                    // Filter users where the String version of the ID starts with the typed text.
                    String input = s.toString();
                    List<UserData> filteredList = new ArrayList<>();
                    for (UserData user : fullUserList) {
                        // Convert user ID to string to perform "startsWith" check.
                        if (String.valueOf(user.getId()).startsWith(input)) {
                            filteredList.add(user);
                        }
                    }
                    // If no match is found, display a hint.
                    if (filteredList.isEmpty()) {
                        textViewHint.setText("No user found with ID starting with \"" + input + "\"");
                        textViewHint.setVisibility(View.VISIBLE);
                        recyclerViewUsers.setVisibility(View.GONE);
                    } else {
                        textViewHint.setVisibility(View.GONE);
                        recyclerViewUsers.setVisibility(View.VISIBLE);
                        userAdapter.updateData(filteredList);
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                // No action needed here.
            }
        });

        // Clear button resets the search box and displays the full list.
        buttonClear.setOnClickListener(v -> {
            editTextSearch.setText("");
            buttonClear.setVisibility(View.GONE);
            userAdapter.updateData(fullUserList);
            textViewHint.setVisibility(View.GONE);
            recyclerViewUsers.setVisibility(View.VISIBLE);
        });
    }

    /**
     * Loads all users from the Firestore using UserService.
     */
    private void loadUsers() {
        userService.getAllUsers(new OnSuccessListener<List<UserData>>() {
            @Override
            public void onSuccess(List<UserData> users) {
                fullUserList = users;
                userAdapter.updateData(fullUserList);
                textViewHint.setVisibility(View.GONE);
                recyclerViewUsers.setVisibility(View.VISIBLE);
            }
        }, new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                textViewHint.setText("Error loading users: " + e.getMessage());
                textViewHint.setVisibility(View.VISIBLE);
                recyclerViewUsers.setVisibility(View.GONE);
                Toast.makeText(UserSearchActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Handles click events on a user in the list.
     * For example, launch Admin_Profile_activity to view detailed profile.
     */
    @Override
    public void onUserClick(UserData user) {
        Intent intent = new Intent(this, Admin_Profile_activity.class);
        intent.putExtra("user_id", user.getId());
        intent.putExtra("userName", user.getName());
        intent.putExtra("userEmail", user.getEmail());
        intent.putExtra("userPhone", String.valueOf(user.getPhoneNum()));
        intent.putExtra("userIntro", user.getIntroduction());
        intent.putExtra("profileImageId", user.getProfileImageId());
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

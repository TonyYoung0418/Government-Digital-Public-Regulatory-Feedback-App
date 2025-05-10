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
import com.example.myapp.search.UserDataSearcher;
import com.example.myapp.service.UserService;
import com.example.myapp.view.adapter.UserAdapter;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Searching Rule:
 *
 * James
 * search users by name James Smith
 * search users by name "James Williams"
 * search users by name James and email user006
 * search users by name Joshua and id 10391
 * search users by id 10012
 * search users by email comp6442
 */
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
        getSupportActionBar().setTitle("Search User");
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
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                buttonClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                if (s.length() == 0) {
                    userAdapter.updateData(fullUserList);
                    textViewHint.setVisibility(View.GONE);
                    recyclerViewUsers.setVisibility(View.VISIBLE);
                } else {
                    List<UserData> filteredList = UserDataSearcher.searchUsers(fullUserList, s.toString());
                    if (filteredList.isEmpty()) {
                        textViewHint.setText("No matching user found for \"" + s + "\"");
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
            public void afterTextChanged(Editable s) { }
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

package com.example.myapp.view.activity;// Add these imports at the top
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.content.Intent;
import android.widget.Toast;

import com.example.myapp.R;
import com.example.myapp.model.UserData;
import com.example.myapp.service.UserService;
import com.example.myapp.view.adapter.UserAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UserSearchActivity extends AppCompatActivity implements UserAdapter.OnUserClickListener {

    private EditText editTextSearch;
    private Button buttonClear;
    private TextView textViewHint;
    private RecyclerView recyclerViewUsers;
    private UserAdapter userAdapter;
    private List<UserData> allUsers = new ArrayList<>();
    private UserService userService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_search);

        userService = UserService.getInstance(this);

        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);
        textViewHint = findViewById(R.id.textViewHint);
        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);

        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(allUsers, this);
        recyclerViewUsers.setAdapter(userAdapter);

        loadAllUsers(); // load users initially

        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                buttonClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);

                if (s.length() == 0) {
                    userAdapter.updateData(allUsers);
                    textViewHint.setVisibility(View.GONE);
                    return;
                }

                try {
                    int userId = Integer.parseInt(s.toString());
                    userService.findUserById(
                            userId,
                            user -> {
                                userAdapter.updateData(Collections.singletonList(user));
                                textViewHint.setVisibility(View.GONE);
                            },
                            e -> {
                                textViewHint.setText("No user found with ID " + userId);
                                textViewHint.setVisibility(View.VISIBLE);
                                userAdapter.updateData(new ArrayList<>());
                            }
                    );
                } catch (NumberFormatException e) {
                    textViewHint.setText("Invalid ID format");
                    textViewHint.setVisibility(View.VISIBLE);
                    userAdapter.updateData(new ArrayList<>());
                }
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });

        buttonClear.setOnClickListener(v -> {
            editTextSearch.setText("");
            userAdapter.updateData(allUsers);
            textViewHint.setVisibility(View.GONE);
        });
    }

    private void loadAllUsers() {
        userService.getAllUsers(
                users -> {
                    allUsers = users;
                    userAdapter.updateData(users);
                },
                error -> Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    public void onUserClick(UserData user) {
        Intent intent = new Intent(this, Admin_Profile_activity.class);
        intent.putExtra("user_id", user.getId());
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}

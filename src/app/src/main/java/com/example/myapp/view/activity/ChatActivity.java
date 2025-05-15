/**
 * Activity for displaying and sending chat messages in a conversation UI.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Initializing the RecyclerView with a ChatAdapter</li>
 *   <li>Configuring the RecyclerView to stack messages from the end</li>
 *   <li>Setting up ChatViewModel to observe messages LiveData</li>
 *   <li>Handling user input and Send button to dispatch new messages</li>
 * </ul>
 *
 * @author Zhihao Li (u7985777)
 */
package com.example.myapp.view.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button;

import com.example.myapp.R;
import com.example.myapp.viewmodel.ChatViewModel;
import com.example.myapp.view.adapter.ChatAdapter;

public class ChatActivity extends AppCompatActivity {
    // ViewModel managing chat message data
    private ChatViewModel vm;
    // Adapter binding chat messages to RecyclerView
    private ChatAdapter   adapter;
    // RecyclerView displaying the list of messages
    private RecyclerView  rv;
    // EditText for entering new messages
    private EditText      et;
    // Button to send the entered message
    private Button        btn;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        // Inflate the chat activity layout
        setContentView(R.layout.activity_chat);

        // Bind UI components by their IDs
        rv      = findViewById(R.id.recyclerChat);
        et      = findViewById(R.id.editTextInput);
        btn     = findViewById(R.id.buttonSend);

        // Initialize the adapter for message items
        adapter = new ChatAdapter();

        // Configure RecyclerView with a vertical layout manager
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        // Ensure new messages appear at the bottom
        layoutManager.setStackFromEnd(true);
        rv.setLayoutManager(layoutManager);
        rv.setAdapter(adapter);

        // Obtain the ViewModel instance for chat
        vm = new ViewModelProvider(this).get(ChatViewModel.class);

        // Observe the messages LiveData to update UI on data changes
        vm.getMessages().observe(this, list -> {
            adapter.submitList(list);
            // Scroll to the latest message
            rv.scrollToPosition(list.size() - 1);
        });

        // Handle Send button clicks
        btn.setOnClickListener(v -> {
            String text = et.getText().toString().trim();
            // Ignore empty input
            if (text.isEmpty()) return;
            // Clear input field after reading text
            et.setText("");
            // Send message through the ViewModel
            vm.sendMessage(text);
        });
    }
}

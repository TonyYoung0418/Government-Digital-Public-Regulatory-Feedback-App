package com.example.myapp.view.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapp.viewmodel.ChatViewModel;
import com.example.myapp.view.adapter.ChatAdapter;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button;


import com.example.myapp.R;

public class ChatActivity extends AppCompatActivity {
    private ChatViewModel vm;
    private ChatAdapter   adapter;
    private RecyclerView  rv;
    private EditText      et;
    private Button        btn;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_chat);

        rv      = findViewById(R.id.recyclerChat);
        et      = findViewById(R.id.editTextInput);
        btn     = findViewById(R.id.buttonSend);
        adapter = new ChatAdapter();

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rv.setLayoutManager(layoutManager);
        rv.setAdapter(adapter);

        vm = new ViewModelProvider(this)
                .get(ChatViewModel.class);

        vm.getMessages().observe(this, list -> {
            adapter.submitList(list);
            rv.scrollToPosition(list.size() - 1);
        });

        btn.setOnClickListener(v -> {
            String text = et.getText().toString().trim();
            if (text.isEmpty()) return;
            et.setText("");
            vm.sendMessage(text);
        });
    }
}

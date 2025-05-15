package com.example.myapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.myapp.ai.ILLMClient;
import com.example.myapp.ai.Message;
import com.example.myapp.factory_observer.LLMClientFactory;
import com.example.myapp.data.local.ChatDatabase;
import com.example.myapp.data.local.ChatMessage;
import com.example.myapp.data.local.ChatMessageDao;
import com.example.myapp.ai.ChatSystemPrompt;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for the chat UI.
 * Maintains LiveData of all messages in the chat.
 * Handles sending user messages and receiving LLM responses.
 *
 * Author: Zhihao Li (u7985777)
 */
public class ChatViewModel extends AndroidViewModel {
    private final ChatMessageDao dao;
    private final LiveData<List<ChatMessage>> messages;
    private final ILLMClient client;

    public ChatViewModel(@NonNull Application application) {
        super(application);

        ChatDatabase db = ChatDatabase.getInstance(application);
        dao = db.chatMessageDao();

        messages = dao.getAllMessages();

        client = LLMClientFactory.create();
    }


    public LiveData<List<ChatMessage>> getMessages() {
        return messages;
    }


    // in ChatViewModel or wherever sendMessage lives
    public void sendMessage(String text) {
        long ts = System.currentTimeMillis();
        ChatMessage userMsg = new ChatMessage(text, true, ts);
        new Thread(() -> dao.insert(userMsg)).start();

        // Build the message list: system prompt + user text
        List<Message> payload = new ArrayList<>();
        payload.add(new Message("system", ChatSystemPrompt.SYSTEM_PROMPT));
        payload.add(new Message("user",   text));

        client.ask(payload, new ILLMClient.Callback() {
            @Override public void onSuccess(String answer) {
                ChatMessage aiMsg = new ChatMessage(answer, false, System.currentTimeMillis());
                new Thread(() -> dao.insert(aiMsg)).start();
            }
            @Override public void onFailure(Throwable t) {
                ChatMessage errMsg = new ChatMessage("Error: " + t.getMessage(), false, System.currentTimeMillis());
                new Thread(() -> dao.insert(errMsg)).start();
            }
        });
    }
}

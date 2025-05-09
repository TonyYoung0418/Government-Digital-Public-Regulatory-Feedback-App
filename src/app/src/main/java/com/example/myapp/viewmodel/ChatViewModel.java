package com.example.myapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.myapp.ai.ILLMClient;
import com.example.myapp.factory_observer.LLMClientFactory;
import com.example.myapp.data.local.ChatDatabase;
import com.example.myapp.data.local.ChatMessage;
import com.example.myapp.data.local.ChatMessageDao;

import java.util.List;

/**
 * ViewModel for the chat screen.
 * - Exposes LiveData of all messages.
 * - Inserts user messages immediately.
 * - Calls the LLM client and inserts AI replies when ready.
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


    public void sendMessage(String text) {
        long ts = System.currentTimeMillis();

        ChatMessage userMsg = new ChatMessage(text, true, ts);
        new Thread(() -> dao.insert(userMsg)).start();


        client.ask(text, new ILLMClient.Callback() {
            @Override
            public void onSuccess(String answer) {

                ChatMessage aiMsg = new ChatMessage(answer, false, System.currentTimeMillis());
                new Thread(() -> dao.insert(aiMsg)).start();
            }

            @Override
            public void onFailure(Throwable t) {

                ChatMessage errMsg = new ChatMessage("Error: " + t.getMessage(), false, System.currentTimeMillis());
                new Thread(() -> dao.insert(errMsg)).start();
            }
        });
    }
}

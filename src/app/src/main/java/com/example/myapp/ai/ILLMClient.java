package com.example.myapp.ai;

import java.util.List;

public interface ILLMClient {
    // New API: send a sequence of messages (system+user)
    void ask(List<Message> messages, Callback cb);

    // Legacy convenience: wrap a single user message
    default void ask(String question, Callback cb) {
        ask(List.of(new Message("user", question)), cb);
    }

    interface Callback {
        void onSuccess(String answer);
        void onFailure(Throwable t);
    }
}

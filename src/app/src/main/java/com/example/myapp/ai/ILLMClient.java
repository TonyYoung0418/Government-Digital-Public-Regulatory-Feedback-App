package com.example.myapp.ai;

public interface ILLMClient {
    void ask(String question, Callback cb);
    interface Callback {
        void onSuccess(String answer);
        void onFailure(Throwable t);
    }
}


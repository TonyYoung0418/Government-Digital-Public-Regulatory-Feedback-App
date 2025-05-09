package com.example.myapp.service;

import android.util.Log;
import com.example.myapp.BuildConfig;
import com.example.myapp.ai.ILLMClient;
import com.example.myapp.ai.LLMClientFactory;

/**
 * Service layer for Large-Language-Model Q&A.
 * Delegates to an ILLMClient (e.g. HuggingFaceClient) via the factory.
 */
public class LLMService {
    private static final String TAG = "LLMService";

    // Create the client just once, using the URL & token from BuildConfig
    private final ILLMClient client = LLMClientFactory.create();

    /** Callback interface for delivering answers */
    public interface QACallback {
        void onAnswer(String answer);
    }

    /**
     * Ask a natural-language question. Results come back asynchronously
     * via the QACallback.onAnswer(...) method.
     */
    public void askQuestion(String question, QACallback cb) {
        client.ask(question, new ILLMClient.Callback() {
            @Override
            public void onSuccess(String ans) {
                Log.d(TAG, "LLM answer: " + ans);
                cb.onAnswer(ans);
            }
            @Override
            public void onFailure(Throwable t) {
                Log.e(TAG, "LLM call failed", t);
                cb.onAnswer("Error: " + t.getMessage());
            }
        });
    }
}

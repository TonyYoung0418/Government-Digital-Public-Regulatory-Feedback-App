package com.example.myapp.factory_observer;

import com.example.myapp.BuildConfig;
import com.example.myapp.ai.GeminiClient;
import com.example.myapp.ai.ILLMClient;

/**
 * Factory for producing the single GeminiClient instance.
 */
public class LLMClientFactory {
    /**
     * Always returns a GeminiClient whose URL already contains the API key and RPC.
     */
    public static ILLMClient create() {
        return new GeminiClient(BuildConfig.GEMINI_API_URL);
    }
}

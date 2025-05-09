package com.example.myapp.ai;

import com.example.myapp.BuildConfig;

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

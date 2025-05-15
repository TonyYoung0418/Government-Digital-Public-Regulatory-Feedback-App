package com.example.myapp.factory_observer;

import com.example.myapp.BuildConfig;
import com.example.myapp.ai.GeminiClient;
import com.example.myapp.ai.ILLMClient;


/**
 * Factory class for creating the singleton instance of a large language model (LLM) client.
 * The client uses the Gemini API and is configured with an API key.
 *
 * Author: Feiran Wu u7896083
 */
public class LLMClientFactory {

    /**
     * Creates and returns a GeminiClient using the API URL from BuildConfig.
     *
     * @return ILLMClient instance (currently GeminiClient)
     */
    public static ILLMClient create() {
        return new GeminiClient(BuildConfig.GEMINI_API_URL);
    }
}

package com.example.myapp.ai;

import okhttp3.*;
import org.json.*;
import java.io.IOException;
import java.util.List;

/**
 * GeminiClient is an implementation of the ILLMClient interface that interacts with a
 * large language model endpoint (Gemini API). It sends user and system messages,
 * builds a JSON request, and asynchronously processes the API response.
 *
 * Author: Zhihao Li (u7985777)
 */
public class GeminiClient implements ILLMClient {

    // MediaType used for JSON requests
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    // HTTP client used for making requests
    private final OkHttpClient http = new OkHttpClient();

    // The URL endpoint for the Gemini API
    private final String apiUrl;

    /**
     * Constructs a GeminiClient with the given API URL.
     *
     * @param apiUrl the endpoint of the Gemini API
     */
    public GeminiClient(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    /**
     * Builds a single string prompt by concatenating all system and user messages.
     *
     * @param messages a list of messages to include in the prompt
     * @return a formatted string to be sent to the language model
     */
    private String buildPrompt(List<Message> messages) {
        StringBuilder sb = new StringBuilder();
        for (Message m : messages) {
            if ("system".equals(m.role)) {
                sb.append("[System]\n").append(m.content).append("\n\n");
            } else {
                sb.append(m.content).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Sends a prompt constructed from a list of messages to the Gemini API and handles the asynchronous response.
     *
     * @param messages list of system/user messages
     * @param cb callback to handle success or failure
     */
    @Override
    public void ask(List<Message> messages, Callback cb) {
        String prompt = buildPrompt(messages);

        // Now reuse your existing logic, just passing `prompt` instead of `question`
        JSONObject part = new JSONObject();
        try {
            part.put("text", prompt);
            JSONObject container = new JSONObject();
            container.put("parts", new JSONArray().put(part));
            JSONObject root = new JSONObject();
            root.put("contents", new JSONArray().put(container));

            RequestBody body = RequestBody.create(root.toString(), JSON);
            Request req = new Request.Builder()
                    .url(apiUrl)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .build();

            http.newCall(req).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    cb.onFailure(e);
                }
                @Override
                public void onResponse(Call call, Response resp) throws IOException {
                    String text = resp.body() != null ? resp.body().string() : "";
                    if (!resp.isSuccessful()) {
                        cb.onFailure(new IOException("HTTP " + resp.code() + ": " + text));
                        return;
                    }
                    try {
                        JSONObject r = new JSONObject(text);
                        JSONArray  cands = r.getJSONArray("candidates");
                        JSONObject first = cands.getJSONObject(0);
                        JSONObject content = first.getJSONObject("content");
                        JSONArray  parts = content.getJSONArray("parts");
                        String     answer = parts.getJSONObject(0).getString("text");
                        cb.onSuccess(answer);
                    } catch (JSONException je) {
                        cb.onFailure(je);
                    }
                }
            });

        } catch (JSONException e) {
            cb.onFailure(e);
        }
    }
}

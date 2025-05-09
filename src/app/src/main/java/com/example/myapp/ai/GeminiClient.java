package com.example.myapp.ai;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

/**
 * GeminiClient
 *
 * Sends a "generateContent" request to the full Gemini endpoint (including API key)
 * and parses the JSON response out of the "candidates[0].content.parts[0].text" field.
 */
public class GeminiClient implements ILLMClient {
    /** Content type for JSON payloads. */
    private static final MediaType JSON =
            MediaType.get("application/json; charset=utf-8");

    /** Shared HTTP client. */
    private final OkHttpClient http = new OkHttpClient();

    /** Full URL including :generateContent and ?key=… */
    private final String apiUrl;

    /**
     * @param apiUrl full endpoint, e.g.
     *               https://generativelanguage.googleapis.com/v1beta/models/
     *               gemini-2.0-flash:generateContent?key=YOUR_API_KEY
     */
    public GeminiClient(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    /**
     * Ask the model a question by building the "contents" payload:
     *
     * {
     *   "contents": [
     *     {
     *       "parts": [ { "text": "QUESTION HERE" } ]
     *     }
     *   ]
     * }
     *
     * and POST it to apiUrl.
     */
    @Override
    public void ask(String question, Callback cb) {
        // 1) Build JSON payload according to generateContent spec
        JSONObject part = new JSONObject();
        try {
            part.put("text", question);
            JSONObject container = new JSONObject();
            container.put("parts", new JSONArray().put(part));
            JSONObject root = new JSONObject();
            root.put("contents", new JSONArray().put(container));

            String bodyJson = root.toString();
            RequestBody body = RequestBody.create(bodyJson, JSON);

            // 2) Build and send request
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
                    // 3) Parse: candidates → content → parts → text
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
            // Shouldn’t happen for simple tree build
            cb.onFailure(e);
        }
    }
}

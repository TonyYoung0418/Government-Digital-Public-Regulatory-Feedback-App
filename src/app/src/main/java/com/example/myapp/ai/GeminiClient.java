package com.example.myapp.ai;

import okhttp3.*;
import org.json.*;
import java.io.IOException;
import java.util.List;

public class GeminiClient implements ILLMClient {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private final OkHttpClient http = new OkHttpClient();
    private final String apiUrl;

    public GeminiClient(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    /** Build a single prompt string by concatenating all system/user messages. */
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

    /** New overload: takes a list of messages. */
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

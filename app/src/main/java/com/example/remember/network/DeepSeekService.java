package com.example.remember.network;

import com.example.remember.BuildConfig;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;

public class DeepSeekService {

    // API Key 现在从 BuildConfig 读取（由 local.properties 注入，不会提交到 Git）
    private static final String API_KEY = BuildConfig.DEEPSEEK_API_KEY;

    private static final String URL =
            "https://api.deepseek.com/chat/completions";

    private final OkHttpClient client = new OkHttpClient();

    public interface Callback {
        void onSuccess(String result);
        void onFailure(String error);
    }

    public void analyze(String content, Callback callback) {

        try {

            JSONObject json = new JSONObject();

            json.put("model", "deepseek-chat");

            JSONArray messages = new JSONArray();

            JSONObject userMsg = new JSONObject();

            userMsg.put("role", "user");

            userMsg.put("content", content);

            messages.put(userMsg);

            json.put("messages", messages);

            RequestBody body = RequestBody.create(
                    json.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(URL)
                    .addHeader("Authorization", "Bearer " + API_KEY)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new okhttp3.Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onFailure(e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response)
                        throws IOException {

                    if (response.body() == null) {
                        callback.onFailure("empty response");
                        return;
                    }

                    String result = response.body().string();

                    try {

                        JSONObject obj = new JSONObject(result);

                        String text = obj
                                .getJSONArray("choices")
                                .getJSONObject(0)
                                .getJSONObject("message")
                                .getString("content");

                        callback.onSuccess(text);

                    } catch (Exception e) {
                        callback.onFailure(e.getMessage());
                    }
                }
            });

        } catch (Exception e) {
            callback.onFailure(e.getMessage());
        }
    }
}
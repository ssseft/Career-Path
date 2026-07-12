package com.example.wpqkf;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;

public class Test_to_Assistants_api extends AppCompatActivity {

    private EditText inputEditText;
    private Button sendButton;
    private TextView resultTextView;
    private OkHttpClient client = new OkHttpClient();

    private String url_to_return_run_real = "";
    private String url_to_message = "";

    private Handler handler = new Handler();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_to_assistants_api);

        inputEditText = findViewById(R.id.inputEditText);
        sendButton = findViewById(R.id.sendButton);
        resultTextView = findViewById(R.id.resultTextView);

        sendButton.setOnClickListener(v -> {
            String inputText = inputEditText.getText().toString();
            try {
                postRequest(inputText);  // 사용자 입력 값을 API 요청에 사용
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    void postRequest(String userInput) throws IOException {
        String url_to_run = "https://api.openai.com/v1/threads/runs";
        String url_to_return_run = "https://api.openai.com/v1/threads/{thread_id}/runs/{run_id}";

        JSONObject message = new JSONObject();
        try {
            message.put("role", "user");
            message.put("content", userInput);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        JSONArray messages = new JSONArray();
        messages.put(message);

        JSONObject thread = new JSONObject();
        try {
            thread.put("messages", messages);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        JSONObject json = new JSONObject();
        try {
            json.put("assistant_id", "asst_oDrlIAhcd5u8A4G4UH99ESmr");
            json.put("thread", thread);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        MediaType MEDIA_TYPE3 = MediaType.parse("application/json; charset=utf-8");
        RequestBody body3 = RequestBody.create(json.toString(), MEDIA_TYPE3);

        Request request3 = new Request.Builder()
                .url(url_to_run)
                .addHeader("Content-Type", "application/json")
           .addHeader("OpenAI-Beta", "assistants=v1")
                .post(body3)
                .build();

        Log.e("Firebase", "json 보여주기");
        Log.e("Firebase", json.toString());

        client.newCall(request3).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    throw new IOException("Unexpected code " + response);
                } else {
                    String responseBody = response.body().string();
                    try {
                        JSONObject jsonResponse = new JSONObject(responseBody);
                        String runId = jsonResponse.getString("id");
                        String threadId = jsonResponse.getString("thread_id");
                        url_to_return_run_real = url_to_return_run.replace("{thread_id}", threadId).replace("{run_id}", runId);
                        url_to_message = "https://api.openai.com/v1/threads/" + threadId + "/messages";

                        fetchMessages2(url_to_return_run_real);
                    } catch (JSONException e) {
                        Log.e("MainActivity", "JSON parsing error", e);
                    }
                }
            }
        });
    }

    private void fetchMessages2(String url) {
        Request request = new Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .addHeader("OpenAI-Beta", "assistants=v1")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("MainActivity", "Failed to fetch run details", e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    Log.e("MainActivity", "Failed to fetch run details: " + response);
                } else {
                    String responseBody = response.body().string();
                    try {
                        JSONObject jsonResponse = new JSONObject(responseBody);
                        String status = jsonResponse.getString("status");
                        Log.i("MainActivity", "Run status: " + status);
                        if ("in_progress".equals(status)) {
                            handler.postDelayed(() -> fetchMessages2(url), 500);
                        } else {
                            fetchMessages(url_to_message);
                        }
                    } catch (JSONException e) {
                        Log.e("MainActivity", "JSON parsing error", e);
                    }
                }
            }
        });
    }

    private void fetchMessages(String url) {
        Request request = new Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .addHeader("OpenAI-Beta", "assistants=v1")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("MainActivity", "Failed to fetch messages", e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    Log.e("MainActivity", "Failed to fetch messages: " + response);
                } else {
                    String responseBody = response.body().string();
                    try {
                        JSONObject jsonObject = new JSONObject(responseBody);
                        JSONArray messages = jsonObject.getJSONArray("data");
                        for (int i = 0; i < messages.length(); i++) {
                            JSONObject message = messages.getJSONObject(i);
                            JSONArray contents = message.getJSONArray("content");
                            for (int j = 0; j < contents.length(); j++) {
                                JSONObject content = contents.getJSONObject(j);
                                if (content.getString("type").equals("text")) {
                                    JSONObject text = content.getJSONObject("text");
                                    String value = text.getString("value");
                                    Log.i("MainActivity", "Extracted Value: " + value);

                                    // Handler를 사용하여 메인 스레드에서 UI 업데이트
                                    handler.post(() -> {
                                        String existingText = resultTextView.getText().toString();
                                        resultTextView.setText(existingText + "\n" + value);  // 기존 텍스트에 새로운 텍스트 추가
                                    });
                                }
                            }
                        }
                    } catch (JSONException e) {
                        Log.e("MainActivity", "JSON parsing error", e);
                    }
                }
            }
        });
    }

}

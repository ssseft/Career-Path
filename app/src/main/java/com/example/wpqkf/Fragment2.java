package com.example.wpqkf;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutionException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class Fragment2 extends Fragment {

    private ListView chatListView;
    private EditText messageEditText;
    private Button sendButton;
    private ArrayAdapter<String> adapter;

    private EditText inputEditText;

    private TextView resultTextView;
    private OkHttpClient client = new OkHttpClient();

    private String url_to_return_run_real = "";
    private String url_to_message = "";
    private ProgressBar progressBar; // 프로그레스바 참조 변수
    private String firstItem = null; // 첫 번째 아이템 임시 저장

    private Handler handler = new Handler();

    // Your API URL and secret key
    private static final String API_URL = "https://cvb709mkmk.apigw.ntruss.com/custom/v1/12804/a710c239aa07936117597516aa01d67770c79cdba86919046b7babe43a0bf242";
    private static final String SECRET_KEY = "cFBTd0ZpV3ZPc2l5ZmNSWXl5eUZCdG9Gd1BOSW9BSGU=";

    public Fragment2() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fag2, container, false);

        chatListView = view.findViewById(R.id.chatListView);
        messageEditText = view.findViewById(R.id.messageEditText);
        sendButton = view.findViewById(R.id.sendButton);
        progressBar = view.findViewById(R.id.progressBar); // 프로그레스바 참조 초기화

        // Initialize ArrayAdapter for the chat messages
        adapter = new ArrayAdapter<>(requireActivity(), android.R.layout.simple_list_item_1);
        chatListView.setAdapter(adapter);

        // Retrieve data from arguments
        Bundle args = getArguments();
        if (args != null && args.containsKey("jsonPayload")) {
            String jsonPayload = args.getString("jsonPayload");
            // Call the method to handle special messages with the received jsonPayload

        }


        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                progressBar.setVisibility(View.VISIBLE);
                String userInput = messageEditText.getText().toString();
                try {
                    postRequest(userInput);
                } catch (IOException e) {
                    Toast.makeText(getActivity(), "Error sending message", Toast.LENGTH_SHORT).show();
                    Log.e("Fragment2", "Failed to send message", e);
                }


            }
        });



        return view;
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
                        handler.post(() -> {
                            try {
                                for (int i = 0; i < messages.length(); i++) {
                                    JSONObject message = messages.getJSONObject(i);
                                    JSONArray contents = message.getJSONArray("content");
                                    for (int j = 0; j < contents.length(); j++) {
                                        JSONObject content = contents.getJSONObject(j);
                                        if (content.getString("type").equals("text")) {
                                            JSONObject text = content.getJSONObject("text");
                                            String value = text.getString("value");
                                            if (firstItem == null) {
                                                // 첫 번째 아이템 임시 저장하고 접두사 "질문: " 추가
                                                firstItem = "답변: " + value;
                                            } else {
                                                // 두 번째 아이템이 추가될 때 접두사 "답변: " 추가
                                                value = "질문: " + value;
                                                adapter.add(value);
                                            }
                                        }
                                    }
                                }

                                // 첫 번째 아이템이 저장되어 있으면 이제 추가
                                if (firstItem != null) {
                                    adapter.insert(firstItem, 1); // 두 번째 위치에 삽입
                                    firstItem = null; // 초기화
                                }

                                adapter.notifyDataSetChanged();
                                progressBar.setVisibility(View.GONE); // 프로그레스바 숨기기
                            } catch (JSONException e) {
                                Log.e("MainActivity", "JSON parsing error", e);
                            }
                        });
                    } catch (JSONException e) {
                        Log.e("MainActivity", "JSON parsing error", e);
                    }
                }
            }

        });
    }



}

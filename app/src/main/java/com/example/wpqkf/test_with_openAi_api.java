package com.example.wpqkf;

import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class test_with_openAi_api extends AppCompatActivity {

    private EditText inputEditText;
    private RecyclerView responseRecyclerView;
    private ResponseAdapter responseAdapter;
    private List<ResponseItem> responseList; // 응답을 저장할 리스트
    private ProgressBar progressBar;
    private String lastResponse = ""; // 마지막으로 받은 응답을 저장할 변수



    private String url_to_return_run_real = "";
    private String url_to_message = "";
    private OkHttpClient client = new OkHttpClient();
    private Handler handler = new Handler();



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_test_with_open_ai_api);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

            Button btn_save_to_jaso = findViewById(R.id.btn_save_to_jaso);
            inputEditText = findViewById(R.id.inputEditText);
            Button sendButton = findViewById(R.id.sendButton);
            Button btn_to_data = findViewById(R.id.btn_to_data); // 추가된 버튼
            progressBar = findViewById(R.id.progressBar);
            responseRecyclerView = findViewById(R.id.responseRecyclerView);
            responseRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            responseList = new ArrayList<>();
            responseAdapter = new ResponseAdapter(responseList);
            responseRecyclerView.setAdapter(responseAdapter);

            btn_save_to_jaso.setOnClickListener(view -> showSaveDialog());
            sendButton.setOnClickListener(view -> sendQuestionToAI(inputEditText.getText().toString()));

            btn_to_data.setOnClickListener(view -> fetchDataAndSendToAI()); // 추가된 기능

            return insets;
        });
    }

    private void fetchDataAndSendToAI() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            DatabaseReference userAccountRef = FirebaseDatabase.getInstance().getReference("UserAccount").child(userId);
            DatabaseReference uhsLectureRef = FirebaseDatabase.getInstance().getReference("uhs_lecture");

            HashMap<String, String> courseDescriptions = new HashMap<>();
            final String[] userJob = new String[1];
            final int[] totalCoursesCount = {0};
            final int[] processedCoursesCount = {0};

            userAccountRef.child("user_job").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    userJob[0] = dataSnapshot.getValue(String.class);
                    for (int i = 1; i <= 4; i++) {
                        userAccountRef.child("SelectedCourses_" + i).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                totalCoursesCount[0] += dataSnapshot.getChildrenCount();
                                for (DataSnapshot courseSnapshot : dataSnapshot.getChildren()) {
                                    String courseName = courseSnapshot.getValue(String.class);
                                    uhsLectureRef.child(courseName).addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                            String description = dataSnapshot.child("교과목설명").getValue(String.class);
                                            courseDescriptions.put(courseName, description);
                                            processedCoursesCount[0]++;
                                            if (processedCoursesCount[0] == totalCoursesCount[0]) {
                                                StringBuilder coursesStringBuilder = new StringBuilder();
                                                for (Map.Entry<String, String> entry : courseDescriptions.entrySet()) {
                                                    coursesStringBuilder.append(entry.getKey()).append(" : ").append(entry.getValue()).append("\n");
                                                }
                                                coursesStringBuilder.append("\n나는 이러한 강의들을 대학교에서 수강했어, 이 강의들을 바탕으로 ").append(userJob[0]).append("이 되기 위한 자기소개서를 작성해줘. 그런데 내가 들은 강의들 중에 내가 원하는 직업이 되기 위한 강의들중에서 내가 원하는 직업과 관련이 있다고 생각하는 강의들을 위주로 너가 판단해서 그 강의들을 들어서 내가 되고 싶은 직업이 되기 위한 역량을 강화했다는 느낌으로 자기 소개서를 작성해줘, 그냥 막 모든 강의들을 말하면서 설명하는게 아니라 이런 강의들을 들으면서 이런 경험을 했고, 배웠고 느꼈다는걸 강조해줘");
                                                sendQuestionToAI(coursesStringBuilder.toString());
                                            }
                                        }

                                        @Override
                                        public void onCancelled(@NonNull DatabaseError databaseError) {
                                        }
                                    });
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError databaseError) {
                            }
                        });
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                }
            });
        }
    }

    private void showSaveDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(test_with_openAi_api.this);
        builder.setTitle("저장할 제목 입력");
        final EditText input = new EditText(test_with_openAi_api.this);
        builder.setView(input);

        builder.setPositiveButton("확인", (dialog, which) -> {
            String title = input.getText().toString().trim();
            if (!TextUtils.isEmpty(title) && !lastResponse.isEmpty()) {
                saveDataToFirebase(title, lastResponse);
            } else {
                Toast.makeText(test_with_openAi_api.this, "제목을 입력하거나 저장할 데이터가 없습니다.", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("취소", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void saveDataToFirebase(String key, String data) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("UserAccount").child(userId).child("jasosu");
            databaseReference.child(key).setValue(data).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(test_with_openAi_api.this, "성공적으로 저장되었습니다.", Toast.LENGTH_SHORT).show();
                    responseAdapter.notifyDataSetChanged(); // 데이터가 변경되었다고 어댑터에 알림
                } else {
                    Log.e("Firebase", "저장 실패", task.getException());
                    Toast.makeText(test_with_openAi_api.this, "저장에 실패했습니다: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(test_with_openAi_api.this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
        }
    }


    private void sendQuestionToAI(String question) {
        progressBar.setVisibility(View.VISIBLE);
        OkHttpClient client = setupClient();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.openai.com")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        OpenAIService service = retrofit.create(OpenAIService.class);
        List<Message> messages = new ArrayList<>();
        messages.add(new Message("user", question));
        GptRequest request = new GptRequest(2000, "gpt-3.5-turbo-0125", messages);
        service.createChatCompletion(request).enqueue(new Callback<GptResponse>() {
            @Override
            public void onResponse(Call<GptResponse> call, Response<GptResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && !response.body().getChoices().isEmpty()) {
                    GptResponse.Choice choice = response.body().getChoices().get(0);
                    if (choice.getMessage() != null) {
                        lastResponse = choice.getMessage().getContent();
                        responseList.add(new ResponseItem(lastResponse));
                        responseAdapter.notifyDataSetChanged();
                    }
                } else {
                    handleResponseError(response);
                }
            }

            @Override
            public void onFailure(Call<GptResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                responseList.add(new ResponseItem("네트워크 오류: " + t.getMessage()));
                responseAdapter.notifyDataSetChanged();
            }
        });
    }

    private OkHttpClient setupClient() {
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        return new OkHttpClient.Builder()
                .connectTimeout(100, TimeUnit.SECONDS)
                .readTimeout(100, TimeUnit.SECONDS)
                .writeTimeout(100, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request originalRequest = chain.request();
                    Request newRequest = originalRequest.newBuilder()
 ();
                    return chain.proceed(newRequest);
                })
                .addInterceptor(loggingInterceptor)
                .build();
    }

    private void handleResponseError(Response<GptResponse> response) {
        try {
            String errorMessage = "응답 실패: " + response.errorBody().string();
            responseList.add(new ResponseItem(errorMessage));
            responseAdapter.notifyDataSetChanged();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /////











}
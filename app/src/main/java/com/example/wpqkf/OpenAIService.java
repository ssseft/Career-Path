package com.example.wpqkf;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface OpenAIService {
    @POST("/v1/chat/completions") // 엔드포인트를 v1/chat/completions로 변경
    @Headers("Content-Type: application/json")
    Call<GptResponse> createChatCompletion(@Body GptRequest request);
}

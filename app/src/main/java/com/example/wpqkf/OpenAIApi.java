package com.example.wpqkf;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface OpenAIApi {
    @Headers({
            "OpenAI-Beta: assistants=v1"
    })
    @POST("v1/threads/{thread_id}/runs")  // 동적으로 thread_id를 받도록 수정
    Call<CustomResponseBody> createRun(@Path("thread_id") String threadId, @Body OpenAIRequestBody requestBody);
}

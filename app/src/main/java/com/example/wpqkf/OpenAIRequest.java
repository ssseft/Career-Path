package com.example.wpqkf;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class OpenAIRequest {
    public static void main(String[] args) {
        try {
            // URL 설정
            URL url = new URL("https://api.openai.com/v1/assistants");
            HttpURLConnection con = (HttpURLConnection) url.openConnection();

            // HTTP 메소드 설정
            con.setRequestMethod("POST");

            // 헤더 추가
            con.setRequestProperty("Content-Type", "application/json");
          
            con.setRequestProperty("OpenAI-Beta", "assistants=v1");

            // 데이터 전송을 위한 설정
            con.setDoOutput(true);

            // JSON 데이터 작성
            String jsonInputString = "{\"instructions\": \"You are a personal math tutor. When asked a question, write and run Python code to answer the question.\", \"name\": \"Math Tutor\", \"tools\": [{\"type\": \"code_interpreter\"}], \"model\": \"gpt-4-turbo\"}";

            // 데이터 전송
            try(OutputStream os = con.getOutputStream()) {
                byte[] input = jsonInputString.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // 응답 코드 확인 (예: 200은 성공)
            int responseCode = con.getResponseCode();
            System.out.println("Response Code : " + responseCode);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

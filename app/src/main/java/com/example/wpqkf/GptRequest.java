package com.example.wpqkf;

import java.util.List;

class Message {
    private String role; // "user" 또는 "assistant"
    private String content; // 메시지 내용

    public Message(String role, String content) {
        this.role = role;
        this.content = content;
    }

    // Getter와 Setter
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}

public class GptRequest {
    private int max_tokens;
    private String model;
    private List<Message> messages; // Message 객체의 리스트

    // 생성자
    public GptRequest(int maxTokens, String model, List<Message> messages) {
        this.max_tokens = maxTokens;
        this.model = model;
        this.messages = messages;
    }

    // Getter와 Setter
    public int getMaxTokens() {
        return max_tokens;
    }

    public void setMaxTokens(int maxTokens) {
        this.max_tokens = maxTokens;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }
}

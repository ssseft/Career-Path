package com.example.wpqkf;

public class OpenAIRequestBody {
    private String thread_id;
    private String assistant_id;

    public OpenAIRequestBody(String thread_id, String assistant_id) {
        this.thread_id = thread_id;
        this.assistant_id = assistant_id;
    }

    // Getter와 Setter
    public String getThread_id() {
        return thread_id;
    }

    public void setThread_id(String thread_id) {
        this.thread_id = thread_id;
    }

    public String getAssistant_id() {
        return assistant_id;
    }

    public void setAssistant_id(String assistant_id) {
        this.assistant_id = assistant_id;
    }
}

package com.example.wpqkf;

public class LectureInfo {
    private String key;
    private String name;

    public LectureInfo(String key, String name) {
        this.key = key;
        this.name = name;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    // toString()을 오버라이드하여 ArrayAdapter에서 강의 이름을 보여줄 수 있도록 합니다.
    @Override
    public String toString() {
        return name;
    }
}
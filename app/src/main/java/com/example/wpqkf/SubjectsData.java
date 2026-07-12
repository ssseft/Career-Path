package com.example.wpqkf;
import java.util.Map;
public class SubjectsData {
    private Map<String, Subject> test123;

    public SubjectsData() {
        // Firebase가 데이터를 자동으로 매핑하기 위해 기본 생성자가 필요합니다.
    }

    // test123 필드에 대한 getter와 setter
    public Map<String, Subject> getTest123() {
        return test123;
    }

    public void setTest123(Map<String, Subject> test123) {
        this.test123 = test123;
    }
}

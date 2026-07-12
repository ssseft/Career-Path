package com.example.wpqkf;

public class Subject {
    private String 교과구분;
    private String 교과목명;
    private int 학기;
    private int 학년;
    private int 학점;

    public Subject() {
        // Firebase가 데이터를 자동으로 매핑하기 위해 기본 생성자가 필요합니다.
    }

    // getter와 setter 메서드
    public String get교과구분() {
        return 교과구분;
    }

    public void set교과구분(String 교과구분) {
        this.교과구분 = 교과구분;
    }

    public String get교과목명() {
        return 교과목명;
    }

    public void set교과목명(String 교과목명) {
        this.교과목명 = 교과목명;
    }

    public int get학기() {
        return 학기;
    }

    public void set학기(int 학기) {
        this.학기 = 학기;
    }

    public int get학년() {
        return 학년;
    }

    public void set학년(int 학년) {
        this.학년 = 학년;
    }

    public int get학점() {
        return 학점;
    }

    public void set학점(int 학점) {
        this.학점 = 학점;
    }
}

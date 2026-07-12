package com.example.wpqkf;

public class lecture_data {
    private String courseType;
    private String courseName;
    private int semester;
    private int grade;
    private int credits;

    // 매개변수가 없는 생성자 추가
    public lecture_data() {
    }

    // 매개변수를 받는 생성자
    public lecture_data(String courseType, String courseName, int semester, int grade, int credits) {
        this.courseType = courseType;
        this.courseName = courseName;
        this.semester = semester;
        this.grade = grade;
        this.credits = credits;
    }

    // Getter methods
    public String getCourseType() { return courseType; }
    public String getCourseName() { return courseName; }
    public int getSemester() { return semester; }
    public int getGrade() { return grade; }
    public int getCredits() { return credits; }

    // Override toString() to easily print course information
    @Override
    public String toString() {
        return "CourseInfo [courseType=" + courseType + ", courseName=" + courseName + ", semester=" + semester + ", grade=" + grade + ", credits=" + credits + "]";
    }
}

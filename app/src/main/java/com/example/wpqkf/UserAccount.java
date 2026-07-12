package com.example.wpqkf;

public class UserAccount {

    private  String user_name;
    private  String user_department;

    private String user_school_number;

    public void setUser_school_number(String user_school_number) {
        this.user_school_number = user_school_number;
    }

    public String getUser_school_number() {
        return user_school_number;
    }

    private  String user_email;
    private  String user_password;


    public void setUser_password(String user_password) {
        this.user_password = user_password;
    }

    public void setUser_email(String user_email) {
        this.user_email = user_email;
    }

    public String getUser_password() {
        return user_password;
    }

    public String getUser_email() {
        return user_email;
    }

    public UserAccount(){};

    public String getUser_name() {
        return user_name;
    }


    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public String getUser_department() {
        return user_department;
    }

    public void setUser_department(String user_department) {
        this.user_department = user_department;
    }
}

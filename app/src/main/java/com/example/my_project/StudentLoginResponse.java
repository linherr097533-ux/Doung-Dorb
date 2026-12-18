package com.example.my_project;

public class StudentLoginResponse {
    private boolean success;
    private String message;
    private Integer id;
    private String full_name;
    private String token;
    public String getToken() { return token; }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Integer getId() { return id; }
    public String getFullName() { return full_name; }
}
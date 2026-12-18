package com.example.my_project;

public class StudentLoginResponse {
    private boolean success;
    private String message;
    private Integer id;
    private String student_id;
    private String full_name;
    private String role;
    private String token;

    public String getToken() { return token; }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Integer getId() { return id; }
    public String getStudentId() { return student_id; }
    public String getFullName() { return full_name; }
    public String getRole() { return role; }
}

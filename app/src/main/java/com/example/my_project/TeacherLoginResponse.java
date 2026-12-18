package com.example.my_project;

import com.google.gson.annotations.SerializedName;

public class TeacherLoginResponse {
    public boolean success;
    public String message;
    public int id;
    public String token;
    @SerializedName("teacher_id") public String teacherId;
    @SerializedName("full_name")  public String fullName;
    @SerializedName("role")       public String role;
}
package com.example.my_project;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class StudentsResponse {
    @SerializedName("success")
    public boolean success;

    @SerializedName("students")
    public List<StudentItem> students;
}
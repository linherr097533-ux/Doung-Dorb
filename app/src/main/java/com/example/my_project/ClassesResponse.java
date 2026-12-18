package com.example.my_project;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ClassesResponse {
    @SerializedName("success")
    public boolean success;

    @SerializedName("classes")
    public List<ClassItem> classes;
}
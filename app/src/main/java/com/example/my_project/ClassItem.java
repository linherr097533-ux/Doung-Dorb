package com.example.my_project;

import com.google.gson.annotations.SerializedName;

public class ClassItem {
    @SerializedName("id")
    public int id;

    @SerializedName("class_name")
    public String name;
}
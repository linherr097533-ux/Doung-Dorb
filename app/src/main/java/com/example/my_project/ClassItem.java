package com.example.my_project;

import com.google.gson.annotations.SerializedName;

public class ClassItem {
    @SerializedName("id")
    public int id;

    @SerializedName("class_name")
    public String name;

    @SerializedName("subject_name")
    public String subjectName;

    @SerializedName("schedule_info")
    public String scheduleInfo;

    @SerializedName("teacher_name")
    public String teacherName;

    @SerializedName("student_count")
    public int studentCount;
}

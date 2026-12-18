package com.example.my_project;

import com.google.gson.annotations.SerializedName;

public class AttendanceRecord {
    public int id;

    @SerializedName(value = "date", alternate = {"att_date"})
    public String date;

    public String status;   // present | late | absent | permission

    @SerializedName("class_id")
    public int classId;

    @SerializedName("class_name")
    public String className;

    @SerializedName("subject_name")
    public String subjectName;

    public String note;
}

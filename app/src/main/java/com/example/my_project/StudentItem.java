package com.example.my_project;

import com.google.gson.annotations.SerializedName;

public class StudentItem {
    public static final int UNMARKED = 0, PRESENT = 1, LATE = 2, ABSENT = 3;

    @SerializedName("id")
    public int id;

    @SerializedName("student_id")
    public String studentId;

    @SerializedName("full_name")
    public String name;

    @SerializedName("status")
    public String savedStatus;

    public int status = UNMARKED;

    public String getInitials() {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] p = name.trim().split("\\s+");
        String s = p[0].substring(0, 1);
        if (p.length > 1) s += p[p.length - 1].substring(0, 1);
        return s.toUpperCase();
    }
}
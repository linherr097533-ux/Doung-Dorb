package com.example.my_project;

import com.google.gson.annotations.SerializedName;

public class AttendanceSummary {
    public int total;
    public int attended;
    public int present;
    public int late;
    public int absent;
    public int permission;

    @SerializedName("attendance_rate")
    public double attendanceRate;
}

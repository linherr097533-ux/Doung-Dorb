package com.example.my_project;

import com.google.gson.annotations.SerializedName;

public class StudentItem {
    public static final int UNMARKED = 0, PRESENT = 1, LATE = 2, ABSENT = 3, PERMISSION = 4;

    @SerializedName("id")
    public int id;

    @SerializedName("student_id")
    public String studentId;

    @SerializedName("full_name")
    public String name;

    @SerializedName("email")
    public String email;

    @SerializedName("phone")
    public String phone;

    @SerializedName("status")
    public String savedStatus;

    @SerializedName("note")
    public String note;

    public transient int status = UNMARKED;

    public String getInitials() {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] p = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        if (p[0].length() > 0) {
            int cp = p[0].codePointAt(0);
            sb.appendCodePoint(cp);
        }
        if (p.length > 1 && p[p.length - 1].length() > 0) {
            int cp = p[p.length - 1].codePointAt(0);
            sb.appendCodePoint(cp);
        }
        return sb.toString().toUpperCase();
    }
}

package com.example.my_project;

import java.util.ArrayList;
import java.util.List;

public class SaveRequest {
    public int class_id;
    public String date;
    public List<Record> records = new ArrayList<>();

    public static class Record {
        public int student_id;   // = students.id
        public String status;    // "present" | "late" | "absent"

        public Record(int studentId, String status) {
            this.student_id = studentId;
            this.status = status;
        }
    }
}
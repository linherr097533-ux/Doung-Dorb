package com.example.my_project;

import com.google.gson.Gson;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class AttendanceModelTest {

    private final Gson gson = new Gson();

    @Test
    public void parsesAttendanceRecordWithDateAndSummary() {
        String json = "{"
                + "\"success\":true,"
                + "\"message\":\"Attendance retrieved successfully\","
                + "\"summary\":{\"total\":4,\"attended\":3,\"present\":2,\"late\":1,\"absent\":1,\"permission\":0,\"attendance_rate\":75.0},"
                + "\"records\":[{\"id\":1,\"date\":\"2026-12-18\",\"status\":\"late\",\"class_id\":1,\"class_name\":\"IT Year 1\",\"subject_name\":\"Intro IT\"}]"
                + "}";

        AttendanceListResponse res = gson.fromJson(json, AttendanceListResponse.class);
        assertTrue(res.success);
        assertNotNull(res.summary);
        assertEquals(4, res.summary.total);
        assertEquals(75.0, res.summary.attendanceRate, 0.01);
        assertEquals(1, res.records.size());
        assertEquals("2026-12-18", res.records.get(0).date);
        assertEquals("IT Year 1", res.records.get(0).className);
    }

    @Test
    public void parsesAttendanceRecordAlternateAttDate() {
        String json = "{\"att_date\":\"2026-12-16\",\"status\":\"permission\"}";
        AttendanceRecord rec = gson.fromJson(json, AttendanceRecord.class);
        assertEquals("2026-12-16", rec.date);
        assertEquals("permission", rec.status);
    }

    @Test
    public void studentItemInitialsAreSafeForAsciiAndKhmer() {
        StudentItem ascii = new StudentItem();
        ascii.name = "Doung Dorb";
        assertEquals("DD", ascii.getInitials());

        StudentItem empty = new StudentItem();
        empty.name = "";
        assertEquals("?", empty.getInitials());

        StudentItem khmer = new StudentItem();
        khmer.name = "ឌូង ដប់";
        assertNotNull(khmer.getInitials());
        assertTrue(khmer.getInitials().length() >= 1);
    }

    @Test
    public void parsesStudentsResponseWithoutDuplicateStatusFieldCrash() {
        String json = "{"
                + "\"success\":true,"
                + "\"students\":[{\"id\":3,\"student_id\":\"sala\",\"full_name\":\"Eiv hokly\",\"status\":\"present\",\"note\":null}]"
                + "}";
        StudentsResponse res = gson.fromJson(json, StudentsResponse.class);
        assertTrue(res.success);
        assertEquals(1, res.students.size());
        assertEquals("present", res.students.get(0).savedStatus);
        assertEquals(StudentItem.UNMARKED, res.students.get(0).status);
    }
}

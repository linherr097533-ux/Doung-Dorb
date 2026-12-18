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

    @Test
    public void parsesTeacherLoginResponseWithRoleAndToken() {
        String json = "{"
                + "\"success\":true,"
                + "\"message\":\"ចូលគណនីបានជោគជ័យ\","
                + "\"id\":20,"
                + "\"teacher_id\":\"teacher_demo\","
                + "\"full_name\":\"Demo Teacher\","
                + "\"role\":\"teacher\","
                + "\"token\":\"abc123token\""
                + "}";
        TeacherLoginResponse res = gson.fromJson(json, TeacherLoginResponse.class);
        assertTrue(res.success);
        assertEquals(20, res.id);
        assertEquals("teacher_demo", res.teacherId);
        assertEquals("Demo Teacher", res.fullName);
        assertEquals("teacher", res.role);
        assertEquals("abc123token", res.token);
    }

    @Test
    public void parsesStudentLoginResponseWithRoleAndToken() {
        String json = "{"
                + "\"success\":true,"
                + "\"message\":\"ចូលគណនីបានជោគជ័យ\","
                + "\"id\":32,"
                + "\"student_id\":\"student_demo\","
                + "\"full_name\":\"Demo Student\","
                + "\"role\":\"student\","
                + "\"token\":\"stu123token\""
                + "}";
        StudentLoginResponse res = gson.fromJson(json, StudentLoginResponse.class);
        assertTrue(res.isSuccess());
        assertEquals(Integer.valueOf(32), res.getId());
        assertEquals("student_demo", res.getStudentId());
        assertEquals("Demo Student", res.getFullName());
        assertEquals("student", res.getRole());
        assertEquals("stu123token", res.getToken());
    }

    @Test
    public void serializesSaveRequestForAllAttendanceStatuses() {
        SaveRequest req = new SaveRequest();
        req.class_id = 23;
        req.date = "2026-12-18";
        req.records.add(new SaveRequest.Record(1, "present"));
        req.records.add(new SaveRequest.Record(2, "late"));
        req.records.add(new SaveRequest.Record(3, "absent"));
        req.records.add(new SaveRequest.Record(4, "permission"));

        String json = gson.toJson(req);
        SaveRequest roundTrip = gson.fromJson(json, SaveRequest.class);
        assertEquals(23, roundTrip.class_id);
        assertEquals("2026-12-18", roundTrip.date);
        assertEquals(4, roundTrip.records.size());
        assertEquals("present", roundTrip.records.get(0).status);
        assertEquals("late", roundTrip.records.get(1).status);
        assertEquals("absent", roundTrip.records.get(2).status);
        assertEquals("permission", roundTrip.records.get(3).status);
    }

    @Test
    public void parsesStudentsResponseWithEmailPhoneAndEmptyList() {
        String json = "{"
                + "\"success\":true,"
                + "\"students\":[{\"id\":32,\"student_id\":\"student_demo\",\"full_name\":\"Demo Student\",\"email\":\"student@demo.com\",\"phone\":\"012345678\",\"status\":\"absent\",\"note\":\"Sick\"}]"
                + "}";
        StudentsResponse res = gson.fromJson(json, StudentsResponse.class);
        assertTrue(res.success);
        assertEquals(1, res.students.size());
        StudentItem s = res.students.get(0);
        assertEquals(32, s.id);
        assertEquals("student_demo", s.studentId);
        assertEquals("Demo Student", s.name);
        assertEquals("student@demo.com", s.email);
        assertEquals("012345678", s.phone);
        assertEquals("absent", s.savedStatus);
        assertEquals("Sick", s.note);

        StudentsResponse emptyRes = gson.fromJson("{\"success\":true,\"students\":[]}", StudentsResponse.class);
        assertTrue(emptyRes.success);
        assertNotNull(emptyRes.students);
        assertEquals(0, emptyRes.students.size());
    }
}

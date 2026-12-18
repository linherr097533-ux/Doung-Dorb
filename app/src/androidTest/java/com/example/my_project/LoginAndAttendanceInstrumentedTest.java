package com.example.my_project;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Response;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class LoginAndAttendanceInstrumentedTest {

    private Context context;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        RetrofitClient.init(context);
        RetrofitClient.clearSession(context);
    }

    @After
    public void tearDown() {
        RetrofitClient.clearSession(context);
    }

    @Test
    public void teacherLoginWrongPasswordReturns401() throws Exception {
        Response<TeacherLoginResponse> res = RetrofitClient.getApi()
                .teacherLogin("teacher_demo", "WrongPassword!")
                .execute();
        assertEquals(401, res.code());
        assertFalse(res.isSuccessful());
    }

    @Test
    public void endToEndTeacherLoginAttendanceAndStudentVerification() throws Exception {
        // 1. Teacher Login Success
        Response<TeacherLoginResponse> tRes = RetrofitClient.getApi()
                .teacherLogin("teacher_demo", "TeacherPassword123!")
                .execute();
        assertTrue("Expected 200 for teacher_demo login, got " + tRes.code(), tRes.isSuccessful());
        TeacherLoginResponse tBody = tRes.body();
        assertNotNull(tBody);
        assertTrue(tBody.success);
        assertEquals("teacher", tBody.role);
        assertEquals("teacher_demo", tBody.teacherId);
        assertNotNull(tBody.token);
        assertFalse(tBody.token.trim().isEmpty());

        // Save teacher session synchronously
        context.getSharedPreferences("user", Context.MODE_PRIVATE).edit()
                .clear()
                .putInt("id", tBody.id)
                .putString("teacher_id", tBody.teacherId)
                .putString("name", tBody.fullName != null ? tBody.fullName : "")
                .putString("role", "teacher")
                .putString("token", tBody.token)
                .commit();

        // 2. Verify TeacherMainActivity launches cleanly with session (does not bounce to Login)
        try (ActivityScenario<TeacherMainActivity> scenario = ActivityScenario.launch(
                new Intent(context, TeacherMainActivity.class))) {
            scenario.onActivity(activity -> {
                assertFalse(activity.isFinishing());
            });
        }

        // 3. Teacher me() & assigned classes
        Response<MeResponse> meRes = RetrofitClient.getApi().me().execute();
        assertTrue("Expected 200 from me.php, got " + meRes.code(), meRes.isSuccessful());
        assertNotNull(meRes.body());
        assertTrue(meRes.body().success);
        assertEquals("teacher", meRes.body().role);

        Response<ClassesResponse> clsRes = RetrofitClient.getApi().getClasses(tBody.id).execute();
        assertTrue("Expected 200 from get_classes.php, got " + clsRes.code(), clsRes.isSuccessful());
        assertNotNull(clsRes.body());
        assertTrue(clsRes.body().success);
        assertNotNull(clsRes.body().classes);
        assertFalse("Teacher should have at least 1 assigned class", clsRes.body().classes.isEmpty());
        int assignedClassId = clsRes.body().classes.get(0).id;

        // 4. Load students in assigned class
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        Response<StudentsResponse> stuListRes = RetrofitClient.getApi()
                .getClassStudents(assignedClassId, today)
                .execute();
        assertTrue("Expected 200 from get_class_students.php, got " + stuListRes.code(), stuListRes.isSuccessful());
        assertNotNull(stuListRes.body());
        assertTrue(stuListRes.body().success);
        assertNotNull(stuListRes.body().students);

        Integer demoStudentRowId = null;
        for (StudentItem item : stuListRes.body().students) {
            if ("student_demo".equals(item.studentId)) {
                demoStudentRowId = item.id;
                break;
            }
        }
        assertNotNull("student_demo should be enrolled in teacher_demo's class", demoStudentRowId);

        // 5. Save attendance as present, then update to absent
        SaveRequest reqPresent = new SaveRequest();
        reqPresent.class_id = assignedClassId;
        reqPresent.date = today;
        reqPresent.records.add(new SaveRequest.Record(demoStudentRowId, "present"));
        Response<ApiResponse> savePresentRes = RetrofitClient.getApi().saveAttendance(reqPresent).execute();
        assertTrue("Save present failed: " + savePresentRes.code(), savePresentRes.isSuccessful());
        assertNotNull(savePresentRes.body());
        assertTrue(savePresentRes.body().success);

        SaveRequest reqAbsent = new SaveRequest();
        reqAbsent.class_id = assignedClassId;
        reqAbsent.date = today;
        reqAbsent.records.add(new SaveRequest.Record(demoStudentRowId, "absent"));
        Response<ApiResponse> saveAbsentRes = RetrofitClient.getApi().saveAttendance(reqAbsent).execute();
        assertTrue("Save absent failed: " + saveAbsentRes.code(), saveAbsentRes.isSuccessful());
        assertNotNull(saveAbsentRes.body());
        assertTrue(saveAbsentRes.body().success);

        // Logout teacher
        RetrofitClient.getApi().logout().execute();
        RetrofitClient.clearSession(context);

        // 6. Student Login & verify updated attendance + privacy guard
        Response<StudentLoginResponse> sRes = RetrofitClient.getApi()
                .studentLogin("student_demo", "StudentPassword123!")
                .execute();
        assertTrue("Expected 200 for student_demo login, got " + sRes.code(), sRes.isSuccessful());
        StudentLoginResponse sBody = sRes.body();
        assertNotNull(sBody);
        assertTrue(sBody.isSuccess());
        assertEquals("student", sBody.getRole());
        assertNotNull(sBody.getToken());

        context.getSharedPreferences("user", Context.MODE_PRIVATE).edit()
                .clear()
                .putInt("id", sBody.getId() != null ? sBody.getId() : 0)
                .putString("student_id", sBody.getStudentId())
                .putString("name", sBody.getFullName() != null ? sBody.getFullName() : "")
                .putString("role", "student")
                .putString("token", sBody.getToken())
                .commit();

        Response<AttendanceListResponse> stuAttRes = RetrofitClient.getApi()
                .getStudentAttendance(sBody.getId())
                .execute();
        assertTrue("Expected 200 from get_student_attendance.php", stuAttRes.isSuccessful());
        assertNotNull(stuAttRes.body());
        assertTrue(stuAttRes.body().success);
        assertNotNull(stuAttRes.body().records);

        boolean foundAbsentToday = false;
        for (AttendanceRecord r : stuAttRes.body().records) {
            if (today.equals(r.date) && r.classId == assignedClassId && "absent".equals(r.status)) {
                foundAbsentToday = true;
                break;
            }
        }
        assertTrue("Student should see the updated absent record for today", foundAbsentToday);

        // Attempting to read another student's attendance must fail with 403
        int otherStudentId = demoStudentRowId == 6 ? 7 : 6;
        Response<AttendanceListResponse> otherRes = RetrofitClient.getApi()
                .getStudentAttendance(otherStudentId)
                .execute();
        assertEquals(403, otherRes.code());

        RetrofitClient.getApi().logout().execute();
    }
}

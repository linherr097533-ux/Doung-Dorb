package com.example.my_project;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Body;

public interface ApiService {
    @FormUrlEncoded
    @POST("get_classes.php")
    Call<ClassesResponse> getClasses(@Field("teacher_id") int teacherId);

    @FormUrlEncoded
    @POST("get_student_attendance.php")
    Call<AttendanceListResponse> getStudentAttendance(@Field("student_id") int studentId);

    @FormUrlEncoded
    @POST("get_class_students.php")
    Call<StudentsResponse> getClassStudents(@Field("class_id") int classId,
                                            @Field("date") String date);

    @POST("save_attendance.php")
    Call<StudentLoginResponse> saveAttendance(@Body SaveRequest request);

    @FormUrlEncoded
    @POST("student_login.php")
    Call<StudentLoginResponse> studentLogin(
            @Field("student_id") String studentId,
            @Field("password") String password
    );
    @FormUrlEncoded
    @POST("teacher_login.php")
    Call<TeacherLoginResponse> teacherLogin(
            @Field("teacher_id") String teacherId,
            @Field("password") String password
    );

}
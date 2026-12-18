package com.example.my_project;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AttendanceActivity extends AppCompatActivity {

    private final List<StudentItem> students = new ArrayList<>();
    private StudentAdapter adapter;
    private TextView tvPeriod;
    private ProgressBar progress;
    private int classId;
    private String date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);
        Toast.makeText(this, "AttendanceActivity OPEN",
                Toast.LENGTH_LONG).show();
       // RetrofitClient.init(this);

        classId = getIntent().getIntExtra("class_id", 0);
        String className = getIntent().getStringExtra("class_name");
        date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        tvPeriod = findViewById(R.id.tvPeriod);
        progress = findViewById(R.id.progress);
        Button btnSubmit = findViewById(R.id.btnSubmit);
        RecyclerView rv = findViewById(R.id.rvStudents);

        if (className != null) setTitle(className);

        adapter = new StudentAdapter(students, this::updateCounter);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        btnSubmit.setOnClickListener(v -> submitRoll());

        loadStudents();
    }

    private void loadStudents() {
        progress.setVisibility(View.VISIBLE);
        RetrofitClient.getApi().getClassStudents(classId, date)
                .enqueue(new Callback<StudentsResponse>() {
                    @Override
                    public void onResponse(Call<StudentsResponse> call,
                                           Response<StudentsResponse> res) {
                        progress.setVisibility(View.GONE);

                        if (!res.isSuccessful() || res.body() == null) {
                            Toast.makeText(AttendanceActivity.this,
                                    "HTTP " + res.code(), Toast.LENGTH_LONG).show();
                            return;
                        }

                        StudentsResponse b = res.body();
                        if (b.students == null) {
                            Toast.makeText(AttendanceActivity.this,
                                    "students = null (key JSON មិនត្រូវ)", Toast.LENGTH_LONG).show();
                            return;
                        }

                        students.clear();
                        students.addAll(b.students);
                        Toast.makeText(
                                AttendanceActivity.this,
                                "Class ID: " + classId +
                                        " | Students: " + students.size(),
                                Toast.LENGTH_LONG
                        ).show();

                        for (StudentItem s : students) {
                            if ("present".equals(s.savedStatus)) s.status = StudentItem.PRESENT;
                            else if ("late".equals(s.savedStatus)) s.status = StudentItem.LATE;
                            else if ("absent".equals(s.savedStatus)) s.status = StudentItem.ABSENT;
                        }

                        adapter.notifyDataSetChanged();
                        updateCounter();

                        if (students.isEmpty()) {
                            Toast.makeText(AttendanceActivity.this,
                                    "មិនមានសិស្សក្នុងថ្នាក់នេះ (class_id=" + classId + ")",
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<StudentsResponse> call, Throwable t) {
                        progress.setVisibility(View.GONE);
                        Toast.makeText(AttendanceActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void updateCounter() {
        int marked = 0;
        for (StudentItem s : students) if (s.status != StudentItem.UNMARKED) marked++;
        tvPeriod.setText("Period 1 · " + marked + "/" + students.size());
    }

    private void submitRoll() {
        SaveRequest req = new SaveRequest();
        req.class_id = classId;
        req.date = date;

        for (StudentItem s : students) {
            if (s.status == StudentItem.UNMARKED) {
                Toast.makeText(this, "សូមហៅវត្តមានឱ្យគ្រប់សិស្សសិន", Toast.LENGTH_SHORT).show();
                return;
            }
            String st = s.status == StudentItem.PRESENT ? "present"
                    : s.status == StudentItem.LATE ? "late" : "absent";
            req.records.add(new SaveRequest.Record(s.id, st));
        }

        progress.setVisibility(View.VISIBLE);
        RetrofitClient.getApi().saveAttendance(req)
                .enqueue(new Callback<StudentLoginResponse>() {
                    @Override
                    public void onResponse(Call<StudentLoginResponse> call,
                                           Response<StudentLoginResponse> res) {
                        progress.setVisibility(View.GONE);
                        if (res.isSuccessful()) {
                            Toast.makeText(AttendanceActivity.this,
                                    "បានរក្សាទុកវត្តមាន", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(AttendanceActivity.this,
                                    "Server error: " + res.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<StudentLoginResponse> call, Throwable t) {
                        progress.setVisibility(View.GONE);
                        Toast.makeText(AttendanceActivity.this,
                                "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
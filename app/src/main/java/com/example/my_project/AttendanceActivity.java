package com.example.my_project;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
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
    private TextView tvHeaderTitle;
    private Button btnDate;
    private Button btnSubmit;
    private ProgressBar progress;
    private LinearLayout layoutState;
    private TextView tvStateMessage;
    private Button btnRetry;
    private int classId;
    private String date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
        if (sp.getString("token", "").isEmpty() || !"teacher".equals(sp.getString("role", ""))) {
            startActivity(new Intent(this, LoginChioceActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_attendance);

        classId = getIntent().getIntExtra("class_id", 0);
        String className = getIntent().getStringExtra("class_name");
        date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        tvPeriod = findViewById(R.id.tvPeriod);
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        btnDate = findViewById(R.id.btnDate);
        btnSubmit = findViewById(R.id.btnSubmit);
        progress = findViewById(R.id.progress);
        layoutState = findViewById(R.id.layoutState);
        tvStateMessage = findViewById(R.id.tvStateMessage);
        btnRetry = findViewById(R.id.btnRetry);
        ImageButton btnBack = findViewById(R.id.btnBack);
        RecyclerView rv = findViewById(R.id.rvStudents);

        if (className != null && !className.isEmpty()) {
            tvHeaderTitle.setText(className);
            setTitle(className);
        }
        btnDate.setText(date);
        btnBack.setOnClickListener(v -> finish());
        btnDate.setOnClickListener(v -> pickDate());
        btnRetry.setOnClickListener(v -> loadStudents());

        adapter = new StudentAdapter(students, this::updateCounter);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        btnSubmit.setOnClickListener(v -> submitRoll());

        loadStudents();
    }

    private void pickDate() {
        Calendar cal = Calendar.getInstance();
        try {
            String[] parts = date.split("-");
            cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
        } catch (Exception ignored) {
        }
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            date = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            btnDate.setText(date);
            loadStudents();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadStudents() {
        progress.setVisibility(View.VISIBLE);
        layoutState.setVisibility(View.GONE);
        RetrofitClient.getApi().getClassStudents(classId, date)
                .enqueue(new Callback<StudentsResponse>() {
                    @Override
                    public void onResponse(Call<StudentsResponse> call,
                                           Response<StudentsResponse> res) {
                        if (isFinishing() || isDestroyed()) return;
                        progress.setVisibility(View.GONE);

                        if (res.code() == 401) {
                            RetrofitClient.clearSession(AttendanceActivity.this);
                            Toast.makeText(AttendanceActivity.this, "Session expired", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(AttendanceActivity.this, LoginChioceActivity.class));
                            finishAffinity();
                            return;
                        }

                        if (!res.isSuccessful() || res.body() == null || !res.body().success || res.body().students == null) {
                            String msg = RetrofitClient.extractErrorMessage(res, "Error loading students (" + res.code() + ")");
                            showState(msg, true);
                            return;
                        }

                        students.clear();
                        students.addAll(res.body().students);

                        for (StudentItem s : students) {
                            if ("present".equals(s.savedStatus)) s.status = StudentItem.PRESENT;
                            else if ("late".equals(s.savedStatus)) s.status = StudentItem.LATE;
                            else if ("absent".equals(s.savedStatus)) s.status = StudentItem.ABSENT;
                            else if ("permission".equals(s.savedStatus)) s.status = StudentItem.PERMISSION;
                            else s.status = StudentItem.UNMARKED;
                        }

                        adapter.notifyDataSetChanged();
                        updateCounter();

                        if (students.isEmpty()) {
                            showState("មិនមានសិស្សក្នុងថ្នាក់នេះទេ", false);
                        }
                    }

                    @Override
                    public void onFailure(Call<StudentsResponse> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progress.setVisibility(View.GONE);
                        showState("Network error: " + t.getMessage(), true);
                    }
                });
    }

    private void showState(String message, boolean showRetry) {
        layoutState.setVisibility(View.VISIBLE);
        tvStateMessage.setText(message);
        btnRetry.setVisibility(showRetry ? View.VISIBLE : View.GONE);
    }

    private void updateCounter() {
        int marked = 0;
        for (StudentItem s : students) {
            if (s.status != StudentItem.UNMARKED) marked++;
        }
        tvPeriod.setText(date + " · " + marked + "/" + students.size());
    }

    private void submitRoll() {
        if (students.isEmpty()) {
            Toast.makeText(this, "មិនមានសិស្សសម្រាប់រក្សាទុកទេ", Toast.LENGTH_SHORT).show();
            return;
        }

        SaveRequest req = new SaveRequest();
        req.class_id = classId;
        req.date = date;

        for (StudentItem s : students) {
            if (s.status == StudentItem.UNMARKED) {
                Toast.makeText(this, "សូមហៅវត្តមានឱ្យគ្រប់សិស្សសិន", Toast.LENGTH_SHORT).show();
                return;
            }
            String st;
            if (s.status == StudentItem.PRESENT) st = "present";
            else if (s.status == StudentItem.LATE) st = "late";
            else if (s.status == StudentItem.PERMISSION) st = "permission";
            else st = "absent";
            req.records.add(new SaveRequest.Record(s.id, st));
        }

        progress.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);

        RetrofitClient.getApi().saveAttendance(req)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> res) {
                        if (isFinishing() || isDestroyed()) return;
                        progress.setVisibility(View.GONE);
                        btnSubmit.setEnabled(true);
                        if (res.code() == 401) {
                            RetrofitClient.clearSession(AttendanceActivity.this);
                            startActivity(new Intent(AttendanceActivity.this, LoginChioceActivity.class));
                            finishAffinity();
                            return;
                        }
                        if (res.isSuccessful() && res.body() != null && res.body().success) {
                            Toast.makeText(AttendanceActivity.this,
                                    "បានរក្សាទុកវត្តមាន", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            String msg = RetrofitClient.extractErrorMessage(res, "Server error: " + res.code());
                            Toast.makeText(AttendanceActivity.this, msg, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progress.setVisibility(View.GONE);
                        btnSubmit.setEnabled(true);
                        Toast.makeText(AttendanceActivity.this,
                                "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}

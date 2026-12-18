package com.example.my_project;

import android.app.AlertDialog;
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
    private RecyclerView rv;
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
        RetrofitClient.init(this);

        classId = getIntent().getIntExtra("class_id", 0);
        if (classId <= 0) {
            Toast.makeText(this, "មិនមានព័ត៌មានថ្នាក់រៀនត្រឹមត្រូវទេ", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        String className = getIntent().getStringExtra("class_name");
        String subjectName = getIntent().getStringExtra("subject_name");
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
        rv = findViewById(R.id.rvStudents);

        if (className != null && !className.trim().isEmpty()) {
            String headerText = className.trim();
            if (subjectName != null && !subjectName.trim().isEmpty()) {
                headerText += " · " + subjectName.trim();
            }
            tvHeaderTitle.setText(headerText);
            setTitle(headerText);
        }
        btnDate.setText(date);
        btnBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        btnDate.setOnClickListener(v -> pickDate());
        btnRetry.setOnClickListener(v -> loadStudents());

        adapter = new StudentAdapter(students, this::updateCounter, this::showStudentDetails);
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
        rv.setVisibility(View.GONE);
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
                            students.clear();
                            adapter.notifyDataSetChanged();
                            updateCounter();
                            String msg = RetrofitClient.extractErrorMessage(res, "Error loading students (" + res.code() + ")");
                            showState(msg, true);
                            return;
                        }

                        students.clear();
                        students.addAll(res.body().students);

                        for (StudentItem s : students) {
                            String st = s.savedStatus != null ? s.savedStatus.trim().toLowerCase(Locale.US) : "";
                            if ("present".equals(st)) s.status = StudentItem.PRESENT;
                            else if ("late".equals(st)) s.status = StudentItem.LATE;
                            else if ("absent".equals(st)) s.status = StudentItem.ABSENT;
                            else if ("permission".equals(st)) s.status = StudentItem.PERMISSION;
                            else s.status = StudentItem.UNMARKED;
                        }

                        adapter.notifyDataSetChanged();
                        updateCounter();

                        if (students.isEmpty()) {
                            showState("No students enrolled in this class.\nមិនមានសិស្សក្នុងថ្នាក់នេះទេ", false);
                        } else {
                            rv.setVisibility(View.VISIBLE);
                            layoutState.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onFailure(Call<StudentsResponse> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progress.setVisibility(View.GONE);
                        students.clear();
                        adapter.notifyDataSetChanged();
                        updateCounter();
                        showState("Connection error. Please check your network and try again.\n" + t.getMessage(), true);
                    }
                });
    }

    private void showStudentDetails(StudentItem s) {
        String statusLabel;
        if (s.status == StudentItem.PRESENT) statusLabel = "Present (P)";
        else if (s.status == StudentItem.LATE) statusLabel = "Late (L)";
        else if (s.status == StudentItem.ABSENT) statusLabel = "Absent (A)";
        else if (s.status == StudentItem.PERMISSION) statusLabel = "Permission (E)";
        else statusLabel = "Unmarked";

        StringBuilder msg = new StringBuilder()
                .append("Student ID: ").append(s.studentId != null && !s.studentId.isEmpty() ? s.studentId : "-").append("\n")
                .append("Email: ").append(s.email != null && !s.email.trim().isEmpty() ? s.email.trim() : "-").append("\n")
                .append("Phone: ").append(s.phone != null && !s.phone.trim().isEmpty() ? s.phone.trim() : "-").append("\n")
                .append("Status (").append(date).append("): ").append(statusLabel);
        if (s.note != null && !s.note.trim().isEmpty()) {
            msg.append("\nNote: ").append(s.note.trim());
        }

        new AlertDialog.Builder(this)
                .setTitle(s.name != null && !s.name.isEmpty() ? s.name : "Student Details")
                .setMessage(msg.toString())
                .setPositiveButton("Close", null)
                .show();
    }

    private void showState(String message, boolean showRetry) {
        rv.setVisibility(View.GONE);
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

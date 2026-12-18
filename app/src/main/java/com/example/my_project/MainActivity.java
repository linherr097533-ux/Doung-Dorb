package com.example.my_project;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextView tvName;
    private CircularProgressIndicator progressCredit;
    private TextView tvCredit;
    private TextView tvLegendTotal;
    private TextView tvLegendDone;
    private MeResponse latestMe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sp = getSharedPreferences("user", Context.MODE_PRIVATE);
        String token = sp.getString("token", "");
        if (token.isEmpty() || !"student".equals(sp.getString("role", ""))) {
            startActivity(new Intent(MainActivity.this, LoginChioceActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        String name = sp.getString("name", "");
        tvName = findViewById(R.id.tvName);
        tvName.setText("សូមស្វាគមន៍ " + name);
        tvName.setOnClickListener(v -> openStudentProfile());

        ImageView imgAvatar = findViewById(R.id.imgAvatar);
        if (imgAvatar != null) {
            imgAvatar.setOnClickListener(v -> openStudentProfile());
        }

        progressCredit = findViewById(R.id.progressCredit);
        tvCredit = findViewById(R.id.tvCredit);
        tvLegendTotal = findViewById(R.id.tvLegendTotal);
        tvLegendDone = findViewById(R.id.tvLegendDone);
        progressCredit.setMax(100);
        progressCredit.setProgress(0);
        tvCredit.setText("--");

        MaterialCardView cardSchedule = findViewById(R.id.cardSchedule);
        MaterialCardView cardProgress = findViewById(R.id.cardProgress);
        MaterialCardView cardAttendance = findViewById(R.id.cardAttendance);
        MaterialCardView cardPayment = findViewById(R.id.cardPayment);

        cardSchedule.setOnClickListener(v -> openClassesInfo());
        cardProgress.setOnClickListener(v -> openSummaryInfo());
        cardAttendance.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MyAttendanceActivity.class)));
        cardPayment.setOnClickListener(v -> openStudentProfile());

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_login) {
                startActivity(new Intent(MainActivity.this, LoginChioceActivity.class));
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMeFromApi();
    }

    private void loadMeFromApi() {
        RetrofitClient.getApi().me().enqueue(new Callback<MeResponse>() {
            @Override
            public void onResponse(Call<MeResponse> call, Response<MeResponse> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.code() == 401) {
                    RetrofitClient.clearSession(MainActivity.this);
                    Toast.makeText(MainActivity.this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(MainActivity.this, LoginChioceActivity.class));
                    finishAffinity();
                    return;
                }
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    latestMe = response.body();
                    if (latestMe.full_name != null && !latestMe.full_name.isEmpty()) {
                        tvName.setText("សូមស្វាគមន៍ " + latestMe.full_name);
                        getSharedPreferences("user", Context.MODE_PRIVATE)
                                .edit()
                                .putString("name", latestMe.full_name)
                                .apply();
                    }
                    if (latestMe.summary != null) {
                        AttendanceSummary s = latestMe.summary;
                        progressCredit.setMax(100);
                        if (s.total > 0) {
                            int pct = (int) Math.round(s.attendanceRate);
                            progressCredit.setProgress(Math.max(0, Math.min(100, pct)));
                            tvCredit.setText(String.format(Locale.US, "%.1f%%", s.attendanceRate));
                            if (tvLegendTotal != null) {
                                tvLegendTotal.setText(String.format(Locale.US, "សរុប %d ដង (P:%d · L:%d · A:%d)", s.total, s.present, s.late, s.absent));
                            }
                            if (tvLegendDone != null) {
                                tvLegendDone.setText(String.format(Locale.US, "● ចូលរួម %d/%d ដង", s.present + s.late, s.total));
                            }
                        } else {
                            progressCredit.setProgress(0);
                            tvCredit.setText("--");
                            if (tvLegendTotal != null) {
                                tvLegendTotal.setText("មិនទាន់មានកំណត់ត្រាវត្តមាន");
                            }
                            if (tvLegendDone != null) {
                                tvLegendDone.setText("● 0 ដង");
                            }
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<MeResponse> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                // Keep cached UI and inform user gently if needed
            }
        });
    }

    private void openClassesInfo() {
        StringBuilder sb = new StringBuilder();
        if (latestMe != null && latestMe.classes != null && !latestMe.classes.isEmpty()) {
            List<ClassItem> list = latestMe.classes;
            for (ClassItem c : list) {
                sb.append("• ").append(c.name);
                if (c.subjectName != null && !c.subjectName.isEmpty()) {
                    sb.append(" (").append(c.subjectName).append(")");
                }
                if (c.scheduleInfo != null && !c.scheduleInfo.isEmpty()) {
                    sb.append("\n   កាលវិភាគ: ").append(c.scheduleInfo);
                }
                if (c.teacherName != null && !c.teacherName.isEmpty()) {
                    sb.append("\n   គ្រូបង្រៀន: ").append(c.teacherName);
                }
                sb.append("\n\n");
            }
        } else {
            sb.append("មិនទាន់មានថ្នាក់រៀនត្រូវបានចុះឈ្មោះទេ");
        }
        startActivity(new Intent(this, InfoActivity.class)
                .putExtra("title", "កាលវិភាគ និងថ្នាក់រៀន")
                .putExtra("content", sb.toString().trim()));
    }

    private void openSummaryInfo() {
        StringBuilder sb = new StringBuilder();
        if (latestMe != null && latestMe.summary != null) {
            AttendanceSummary s = latestMe.summary;
            sb.append("អត្រាវត្តមានសរុប: ").append(String.format(Locale.US, "%.1f%%", s.attendanceRate)).append("\n\n")
              .append("• វត្តមាន (Present): ").append(s.present).append("\n")
              .append("• យឺត (Late): ").append(s.late).append("\n")
              .append("• អវត្តមាន (Absent): ").append(s.absent).append("\n")
              .append("• ច្បាប់ (Permission): ").append(s.permission).append("\n")
              .append("• សរុបទាំងអស់ (Total): ").append(s.total);
        } else {
            sb.append("មិនទាន់មានទិន្នន័យវត្តមានទេ");
        }
        startActivity(new Intent(this, InfoActivity.class)
                .putExtra("title", "ស្ថិតិវត្តមានសិក្សា")
                .putExtra("content", sb.toString()));
    }

    private void openStudentProfile() {
        startActivity(new Intent(MainActivity.this, StudentProfileActivity.class));
    }
}

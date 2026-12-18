package com.example.my_project;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherMainActivity extends AppCompatActivity {

    private TextView tvName;
    private MeResponse latestMe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sp = getSharedPreferences("user", Context.MODE_PRIVATE);
        if (sp.getString("token", "").isEmpty() || !"teacher".equals(sp.getString("role", ""))) {
            startActivity(new Intent(this, LoginChioceActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_teacher_main);

        tvName = findViewById(R.id.tvName);
        tvName.setText("សូមស្វាគមន៍ គ្រូ " + sp.getString("name", ""));

        MaterialCardView cardAttendance = findViewById(R.id.cardAttendance);
        cardAttendance.setOnClickListener(v ->
                startActivity(new Intent(this, ClassListActivity.class)));

        MaterialCardView cardScore = findViewById(R.id.cardScore);
        if (cardScore != null) {
            cardScore.setOnClickListener(v -> openTeacherSummary());
        }

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            RetrofitClient.getApi().logout().enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    if (isFinishing() || isDestroyed()) return;
                    finishLogout();
                }

                @Override
                public void onFailure(Call<ApiResponse> call, Throwable t) {
                    if (isFinishing() || isDestroyed()) return;
                    finishLogout();
                }
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        RetrofitClient.getApi().me().enqueue(new Callback<MeResponse>() {
            @Override
            public void onResponse(Call<MeResponse> call, Response<MeResponse> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.code() == 401) {
                    Toast.makeText(TeacherMainActivity.this, "Session expired", Toast.LENGTH_SHORT).show();
                    finishLogout();
                    return;
                }
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    latestMe = response.body();
                    if (latestMe.full_name != null && !latestMe.full_name.isEmpty()) {
                        tvName.setText("សូមស្វាគមន៍ គ្រូ " + latestMe.full_name);
                    }
                }
            }

            @Override
            public void onFailure(Call<MeResponse> call, Throwable t) {
            }
        });
    }

    private void openTeacherSummary() {
        StringBuilder sb = new StringBuilder();
        if (latestMe != null) {
            if (latestMe.summary != null) {
                AttendanceSummary s = latestMe.summary;
                sb.append("ស្ថិតិវត្តមានថ្នាក់បង្រៀនរបស់អ្នក\n")
                  .append("អត្រាវត្តមាន: ").append(String.format(Locale.US, "%.1f%%", s.attendanceRate)).append("\n")
                  .append("Present: ").append(s.present)
                  .append(" | Late: ").append(s.late)
                  .append(" | Absent: ").append(s.absent)
                  .append(" | Permission: ").append(s.permission).append("\n\n");
            }
            if (latestMe.classes != null && !latestMe.classes.isEmpty()) {
                sb.append("ថ្នាក់ដែលបានចាត់តាំង (").append(latestMe.classes.size()).append("):\n");
                for (ClassItem c : latestMe.classes) {
                    sb.append("• ").append(c.name)
                      .append(" (សិស្ស ").append(c.studentCount).append(" នាក់)\n");
                }
            }
        } else {
            sb.append("កំពុងផ្ទុកទិន្នន័យ...");
        }
        startActivity(new Intent(this, InfoActivity.class)
                .putExtra("title", "របាយការណ៍គ្រូបង្រៀន")
                .putExtra("content", sb.toString().trim()));
    }

    private void finishLogout() {
        RetrofitClient.clearSession(this);
        startActivity(new Intent(this, LoginChioceActivity.class));
        finishAffinity();
    }
}

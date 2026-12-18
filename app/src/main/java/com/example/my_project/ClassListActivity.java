package com.example.my_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClassListActivity extends AppCompatActivity {

    private final List<ClassItem> classList = new ArrayList<>();
    private ListView lv;
    private ProgressBar progress;
    private LinearLayout layoutState;
    private TextView tvStateMessage;
    private Button btnRetry;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
        if (sp.getString("token", "").isEmpty() || !"teacher".equals(sp.getString("role", ""))) {
            startActivity(new Intent(this, LoginChioceActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_class_list);
        RetrofitClient.init(this);

        lv = findViewById(R.id.lvClasses);
        progress = findViewById(R.id.progress);
        layoutState = findViewById(R.id.layoutState);
        tvStateMessage = findViewById(R.id.tvStateMessage);
        btnRetry = findViewById(R.id.btnRetry);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        btnRetry.setOnClickListener(v -> loadClasses());

        lv.setOnItemClickListener((parent, view, position, id) -> {
            ClassItem c = classList.get(position);
            Intent i = new Intent(ClassListActivity.this, AttendanceActivity.class);
            i.putExtra("class_id", c.id);
            i.putExtra("class_name", c.name);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadClasses();
    }

    private void loadClasses() {
        int teacherId = getSharedPreferences("user", MODE_PRIVATE).getInt("id", 0);
        progress.setVisibility(View.VISIBLE);
        layoutState.setVisibility(View.GONE);

        RetrofitClient.getApi().getClasses(teacherId)
                .enqueue(new Callback<ClassesResponse>() {
                    @Override
                    public void onResponse(Call<ClassesResponse> call, Response<ClassesResponse> res) {
                        if (isFinishing() || isDestroyed()) return;
                        progress.setVisibility(View.GONE);
                        if (res.code() == 401) {
                            RetrofitClient.clearSession(ClassListActivity.this);
                            Toast.makeText(ClassListActivity.this, "Session expired", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(ClassListActivity.this, LoginChioceActivity.class));
                            finishAffinity();
                            return;
                        }
                        if (res.isSuccessful() && res.body() != null && res.body().success && res.body().classes != null) {
                            classList.clear();
                            classList.addAll(res.body().classes);
                            if (classList.isEmpty()) {
                                showState("មិនមានថ្នាក់ដែលបានចាត់តាំងទេ", false);
                                lv.setAdapter(null);
                                return;
                            }
                            List<String> labels = new ArrayList<>();
                            for (ClassItem c : classList) {
                                StringBuilder label = new StringBuilder(c.name);
                                if (c.subjectName != null && !c.subjectName.isEmpty()) {
                                    label.append(" · ").append(c.subjectName);
                                }
                                label.append(" (សិស្ស ").append(c.studentCount).append(" នាក់)");
                                labels.add(label.toString());
                            }
                            lv.setAdapter(new ArrayAdapter<>(ClassListActivity.this,
                                    android.R.layout.simple_list_item_1, labels));
                        } else {
                            String msg = RetrofitClient.extractErrorMessage(res, "មិនអាចទាញបញ្ជីថ្នាក់បានទេ (" + res.code() + ")");
                            showState(msg, true);
                        }
                    }

                    @Override
                    public void onFailure(Call<ClassesResponse> call, Throwable t) {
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
}

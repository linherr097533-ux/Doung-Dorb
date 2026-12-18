package com.example.my_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClassListActivity extends AppCompatActivity {

    private final List<ClassItem> classList = new ArrayList<>();
    private ArrayAdapter<ClassItem> adapter;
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
        btnBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        btnRetry.setOnClickListener(v -> loadClasses());

        adapter = new ArrayAdapter<ClassItem>(this, 0, classList) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext())
                            .inflate(R.layout.item_class, parent, false);
                }
                ClassItem c = classList.get(position);
                TextView tvName = convertView.findViewById(R.id.tvClassName);
                TextView tvMeta = convertView.findViewById(R.id.tvClassMeta);
                TextView tvCount = convertView.findViewById(R.id.tvStudentCount);

                tvName.setText(c.name != null ? c.name : "");

                StringBuilder meta = new StringBuilder();
                if (c.subjectName != null && !c.subjectName.trim().isEmpty()) {
                    meta.append(c.subjectName.trim());
                }
                if (c.scheduleInfo != null && !c.scheduleInfo.trim().isEmpty()) {
                    if (meta.length() > 0) meta.append(" · ");
                    meta.append(c.scheduleInfo.trim());
                }
                if (meta.length() > 0) {
                    tvMeta.setText(meta.toString());
                    tvMeta.setVisibility(View.VISIBLE);
                } else {
                    tvMeta.setVisibility(View.GONE);
                }

                tvCount.setText(String.format(Locale.US, "%d students · សិស្ស %d នាក់",
                        c.studentCount, c.studentCount));
                return convertView;
            }
        };
        lv.setAdapter(adapter);

        lv.setOnItemClickListener((parent, view, position, id) -> {
            ClassItem c = classList.get(position);
            Intent i = new Intent(ClassListActivity.this, AttendanceActivity.class);
            i.putExtra("class_id", c.id);
            i.putExtra("class_name", c.name);
            i.putExtra("subject_name", c.subjectName);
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
        if (classList.isEmpty()) {
            lv.setVisibility(View.GONE);
        }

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
                            adapter.notifyDataSetChanged();
                            if (classList.isEmpty()) {
                                showState("No assigned classes found.\nមិនមានថ្នាក់ដែលបានចាត់តាំងទេ", false);
                                return;
                            }
                            lv.setVisibility(View.VISIBLE);
                            layoutState.setVisibility(View.GONE);
                        } else {
                            classList.clear();
                            adapter.notifyDataSetChanged();
                            String msg = RetrofitClient.extractErrorMessage(res, "Unable to load assigned classes (" + res.code() + ")");
                            showState(msg, true);
                        }
                    }

                    @Override
                    public void onFailure(Call<ClassesResponse> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progress.setVisibility(View.GONE);
                        classList.clear();
                        adapter.notifyDataSetChanged();
                        showState("Connection error. Please check your network and try again.\n" + t.getMessage(), true);
                    }
                });
    }

    private void showState(String message, boolean showRetry) {
        lv.setVisibility(View.GONE);
        layoutState.setVisibility(View.VISIBLE);
        tvStateMessage.setText(message);
        btnRetry.setVisibility(showRetry ? View.VISIBLE : View.GONE);
    }
}

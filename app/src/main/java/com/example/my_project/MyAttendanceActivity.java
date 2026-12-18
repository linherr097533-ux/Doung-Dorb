package com.example.my_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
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

public class MyAttendanceActivity extends AppCompatActivity {

    private final List<AttendanceRecord> allRecords = new ArrayList<>();
    private final List<AttendanceRecord> filteredRecords = new ArrayList<>();
    private AttendanceSummary serverSummary;
    private ListView lv;
    private TextView tvSummary;
    private ProgressBar progress;
    private LinearLayout layoutState;
    private TextView tvStateMessage;
    private Button btnRetry;
    private EditText etSearch;
    private Button btnFilterAll, btnFilterP, btnFilterL, btnFilterA, btnFilterE;
    private String activeStatusFilter = "";
    private ArrayAdapter<AttendanceRecord> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
        if (sp.getString("token", "").isEmpty() || !"student".equals(sp.getString("role", ""))) {
            startActivity(new Intent(this, LoginChioceActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_my_attendance);

        lv = findViewById(R.id.lvMyAttendance);
        tvSummary = findViewById(R.id.tvSummary);
        progress = findViewById(R.id.progress);
        layoutState = findViewById(R.id.layoutState);
        tvStateMessage = findViewById(R.id.tvStateMessage);
        btnRetry = findViewById(R.id.btnRetry);
        etSearch = findViewById(R.id.etSearch);

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnRefresh = findViewById(R.id.btnRefresh);
        btnBack.setOnClickListener(v -> finish());
        btnRefresh.setOnClickListener(v -> loadAttendance());
        btnRetry.setOnClickListener(v -> loadAttendance());

        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterP = findViewById(R.id.btnFilterP);
        btnFilterL = findViewById(R.id.btnFilterL);
        btnFilterA = findViewById(R.id.btnFilterA);
        btnFilterE = findViewById(R.id.btnFilterE);

        btnFilterAll.setOnClickListener(v -> setStatusFilter(""));
        btnFilterP.setOnClickListener(v -> setStatusFilter("present"));
        btnFilterL.setOnClickListener(v -> setStatusFilter("late"));
        btnFilterA.setOnClickListener(v -> setStatusFilter("absent"));
        btnFilterE.setOnClickListener(v -> setStatusFilter("permission"));
        updateFilterButtons();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applyFilter(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        adapter = new ArrayAdapter<AttendanceRecord>(this, 0, filteredRecords) {
            @NonNull
            @Override
            public View getView(int pos, View v, @NonNull ViewGroup parent) {
                if (v == null) {
                    v = LayoutInflater.from(getContext())
                            .inflate(R.layout.item_my_attendance, parent, false);
                }
                AttendanceRecord r = filteredRecords.get(pos);
                ((TextView) v.findViewById(R.id.tvDate)).setText(r.date != null ? r.date : "-");
                TextView tvClass = v.findViewById(R.id.tvClassName);
                String classLabel = r.className != null ? r.className : "";
                if (r.subjectName != null && !r.subjectName.isEmpty()) {
                    classLabel += classLabel.isEmpty() ? r.subjectName : " · " + r.subjectName;
                }
                if (r.note != null && !r.note.trim().isEmpty()) {
                    classLabel += classLabel.isEmpty() ? r.note.trim() : " · " + r.note.trim();
                }
                tvClass.setText(classLabel);
                tvClass.setVisibility(classLabel.isEmpty() ? View.GONE : View.VISIBLE);

                String st = r.status != null ? r.status.trim().toLowerCase(Locale.US) : "";
                paint((TextView) v.findViewById(R.id.tvP), "present".equals(st), "#1B6B3A");
                paint((TextView) v.findViewById(R.id.tvL), "late".equals(st), "#A04A00");
                paint((TextView) v.findViewById(R.id.tvA), "absent".equals(st), "#C62828");
                paint((TextView) v.findViewById(R.id.tvE), "permission".equals(st), "#1565C0");
                return v;
            }
        };
        lv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAttendance();
    }

    private void setStatusFilter(String status) {
        activeStatusFilter = status;
        updateFilterButtons();
        applyFilter();
    }

    private void updateFilterButtons() {
        styleFilterButton(btnFilterAll, "".equals(activeStatusFilter));
        styleFilterButton(btnFilterP, "present".equals(activeStatusFilter));
        styleFilterButton(btnFilterL, "late".equals(activeStatusFilter));
        styleFilterButton(btnFilterA, "absent".equals(activeStatusFilter));
        styleFilterButton(btnFilterE, "permission".equals(activeStatusFilter));
    }

    private void styleFilterButton(Button btn, boolean active) {
        if (btn == null) return;
        btn.setAlpha(active ? 1.0f : 0.65f);
        btn.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void loadAttendance() {
        int studentId = getSharedPreferences("user", MODE_PRIVATE).getInt("id", 0);
        progress.setVisibility(View.VISIBLE);
        layoutState.setVisibility(View.GONE);

        RetrofitClient.getApi().getStudentAttendance(studentId)
                .enqueue(new Callback<AttendanceListResponse>() {
                    @Override
                    public void onResponse(Call<AttendanceListResponse> call,
                                           Response<AttendanceListResponse> res) {
                        if (isFinishing() || isDestroyed()) return;
                        progress.setVisibility(View.GONE);
                        if (res.code() == 401) {
                            RetrofitClient.clearSession(MyAttendanceActivity.this);
                            Toast.makeText(MyAttendanceActivity.this, "Session expired", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(MyAttendanceActivity.this, LoginChioceActivity.class));
                            finishAffinity();
                            return;
                        }
                        if (res.isSuccessful() && res.body() != null && res.body().success && res.body().records != null) {
                            allRecords.clear();
                            allRecords.addAll(res.body().records);
                            serverSummary = res.body().summary;
                            renderSummary();
                            applyFilter();
                        } else {
                            String msg = RetrofitClient.extractErrorMessage(res, "Server error: " + res.code());
                            showState(msg, true);
                        }
                    }

                    @Override
                    public void onFailure(Call<AttendanceListResponse> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progress.setVisibility(View.GONE);
                        showState("Network error: " + t.getMessage(), true);
                    }
                });
    }

    private void renderSummary() {
        int p = 0, l = 0, a = 0, e = 0;
        double rate;
        if (serverSummary != null) {
            p = serverSummary.present;
            l = serverSummary.late;
            a = serverSummary.absent;
            e = serverSummary.permission;
            rate = serverSummary.attendanceRate;
        } else {
            for (AttendanceRecord r : allRecords) {
                if ("present".equals(r.status)) p++;
                else if ("late".equals(r.status)) l++;
                else if ("absent".equals(r.status)) a++;
                else if ("permission".equals(r.status)) e++;
            }
            int total = p + l + a + e;
            rate = total > 0 ? Math.round(((p + l) * 1000.0) / total) / 10.0 : 0.0;
        }
        tvSummary.setText(String.format(Locale.US,
                "អត្រា %.1f%% · មក %d · យឺត %d · អវត្តមាន %d · ច្បាប់ %d",
                rate, p, l, a, e));
    }

    private void applyFilter() {
        String query = etSearch.getText() != null ? etSearch.getText().toString().trim().toLowerCase(Locale.ROOT) : "";
        filteredRecords.clear();
        for (AttendanceRecord r : allRecords) {
            if (!activeStatusFilter.isEmpty() && !activeStatusFilter.equals(r.status)) {
                continue;
            }
            if (!query.isEmpty()) {
                String hay = ((r.date != null ? r.date : "") + " "
                        + (r.className != null ? r.className : "") + " "
                        + (r.subjectName != null ? r.subjectName : "")).toLowerCase(Locale.ROOT);
                if (!hay.contains(query)) {
                    continue;
                }
            }
            filteredRecords.add(r);
        }
        adapter.notifyDataSetChanged();

        if (filteredRecords.isEmpty()) {
            showState(allRecords.isEmpty() ? "មិនទាន់មានកំណត់ត្រាវត្តមានទេ" : "រកមិនឃើញទិន្នន័យតាមលក្ខខណ្ឌនេះទេ", false);
        } else {
            lv.setVisibility(View.VISIBLE);
            layoutState.setVisibility(View.GONE);
        }
    }

    private void showState(String message, boolean showRetry) {
        lv.setVisibility(View.GONE);
        layoutState.setVisibility(View.VISIBLE);
        tvStateMessage.setText(message);
        btnRetry.setVisibility(showRetry ? View.VISIBLE : View.GONE);
    }

    private void paint(TextView b, boolean active, String hex) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(b.getResources().getDisplayMetrics().density * 8);
        bg.setColor(Color.parseColor(active ? hex : "#EEF1F1"));
        b.setBackground(bg);
        b.setTextColor(active ? Color.WHITE : Color.parseColor("#444444"));
    }
}

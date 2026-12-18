package com.example.my_project;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyAttendanceActivity extends AppCompatActivity {

    private final List<AttendanceRecord> records = new ArrayList<>();
    private ListView lv;
    private TextView tvSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_attendance);

        lv = findViewById(R.id.lvMyAttendance);
        tvSummary = findViewById(R.id.tvSummary);

        int studentId = getSharedPreferences("user", MODE_PRIVATE).getInt("id", 0);

        RetrofitClient.getApi().getStudentAttendance(studentId)
                .enqueue(new Callback<AttendanceListResponse>() {
                    @Override
                    public void onResponse(Call<AttendanceListResponse> call,
                                           Response<AttendanceListResponse> res) {
                        if (res.isSuccessful() && res.body() != null
                                && res.body().records != null) {
                            records.clear();
                            records.addAll(res.body().records);
                            show();
                        } else {
                            Toast.makeText(MyAttendanceActivity.this,
                                    "Server error", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<AttendanceListResponse> call, Throwable t) {
                        Toast.makeText(MyAttendanceActivity.this,
                                "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void show() {
        int p = 0, l = 0, a = 0;
        for (AttendanceRecord r : records) {
            if ("present".equals(r.status)) p++;
            else if ("late".equals(r.status)) l++;
            else if ("absent".equals(r.status)) a++;
        }
        tvSummary.setText("មក " + p + "  ·  យឺត " + l + "  ·  អវត្តមាន " + a);

        lv.setAdapter(new ArrayAdapter<AttendanceRecord>(this, 0, records) {
            @NonNull
            @Override
            public View getView(int pos, View v, @NonNull ViewGroup parent) {
                if (v == null) v = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_my_attendance, parent, false);
                AttendanceRecord r = records.get(pos);
                ((TextView) v.findViewById(R.id.tvDate)).setText(r.date);
                paint((TextView) v.findViewById(R.id.tvP), "present".equals(r.status), "#1B6B3A");
                paint((TextView) v.findViewById(R.id.tvL), "late".equals(r.status), "#A04A00");
                paint((TextView) v.findViewById(R.id.tvA), "absent".equals(r.status), "#C62828");
                return v;
            }
        });
    }

    private void paint(TextView b, boolean active, String hex) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(b.getResources().getDisplayMetrics().density * 8);
        bg.setColor(Color.parseColor(active ? hex : "#EEF1F1"));
        b.setBackground(bg);
        b.setTextColor(active ? Color.WHITE : Color.parseColor("#444444"));
    }
}
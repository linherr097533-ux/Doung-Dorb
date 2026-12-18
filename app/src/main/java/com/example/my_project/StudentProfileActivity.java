package com.example.my_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentProfileActivity extends AppCompatActivity {
    private TextView tvName, tvCode, tvContact, tvGender, tvDob, tvAddress, tvClasses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
        if (sp.getString("token", "").isEmpty() || !"student".equals(sp.getString("role", ""))) {
            startActivity(new Intent(this, LoginChioceActivity.class));
            finish();
            return;
        }

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setFitsSystemWindows(true);
        box.setPadding(48, 48, 48, 48);

        add(box, "ព័ត៌មានរបស់និស្សិត", 24);
        tvName = add(box, "ឈ្មោះ៖ " + sp.getString("name", ""), 18);
        tvCode = add(box, "អត្តលេខ៖ " + sp.getString("student_id", ""), 18);
        tvContact = add(box, "ទំនាក់ទំនង៖ កំពុងផ្ទុក...", 15);
        tvGender = add(box, "ភេទ៖ --", 15);
        tvDob = add(box, "ថ្ងៃខែឆ្នាំកំណើត៖ --", 15);
        tvAddress = add(box, "អាសយដ្ឋាន៖ --", 15);
        tvClasses = add(box, "ថ្នាក់រៀន៖ កំពុងផ្ទុក...", 15);

        button(box, "វត្តមានរបស់ខ្ញុំ", () -> startActivity(new Intent(this, MyAttendanceActivity.class)));
        button(box, "ត្រឡប់ក្រោយ", this::finish);
        button(box, "ចាកចេញ (Logout)", () -> {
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
        setContentView(box);

        loadProfile();
    }

    private void loadProfile() {
        RetrofitClient.getApi().me().enqueue(new Callback<MeResponse>() {
            @Override
            public void onResponse(Call<MeResponse> call, Response<MeResponse> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.code() == 401) {
                    finishLogout();
                    return;
                }
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    MeResponse m = response.body();
                    tvName.setText("ឈ្មោះ៖ " + (m.full_name != null ? m.full_name : ""));
                    tvCode.setText("អត្តលេខ៖ " + (m.code != null ? m.code : ""));
                    String contact = (m.email != null && !m.email.isEmpty() ? m.email : "-")
                            + " / " + (m.phone != null && !m.phone.isEmpty() ? m.phone : "-");
                    tvContact.setText("ទំនាក់ទំនង៖ " + contact);
                    tvGender.setText("ភេទ៖ " + (m.gender != null && !m.gender.isEmpty() ? m.gender : "-"));
                    tvDob.setText("ថ្ងៃខែឆ្នាំកំណើត៖ " + (m.date_of_birth != null && !m.date_of_birth.isEmpty() ? m.date_of_birth : "-"));
                    tvAddress.setText("អាសយដ្ឋាន៖ " + (m.address != null && !m.address.isEmpty() ? m.address : "-"));

                    if (m.classes != null && !m.classes.isEmpty()) {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < m.classes.size(); i++) {
                            if (i > 0) sb.append(", ");
                            sb.append(m.classes.get(i).name);
                        }
                        tvClasses.setText("ថ្នាក់រៀន៖ " + sb);
                    } else {
                        tvClasses.setText("ថ្នាក់រៀន៖ មិនទាន់មាន");
                    }
                }
            }

            @Override
            public void onFailure(Call<MeResponse> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(StudentProfileActivity.this, "មិនអាចទាញព័ត៌មានថ្មីបានទេ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void finishLogout() {
        RetrofitClient.clearSession(this);
        startActivity(new Intent(this, LoginChioceActivity.class));
        finishAffinity();
    }

    private TextView add(LinearLayout box, String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setPadding(0, 14, 0, 14);
        box.addView(t);
        return t;
    }

    private void button(LinearLayout box, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(v -> action.run());
        box.addView(b);
    }
}

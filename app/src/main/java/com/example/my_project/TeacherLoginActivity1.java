package com.example.my_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherLoginActivity1 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RetrofitClient.init(this);
        setContentView(R.layout.activity_teacher_login1);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        EditText etId = findViewById(R.id.etTeacherId);
        EditText etPass = findViewById(R.id.etPassword);
        Button btn = findViewById(R.id.btnLogin);
        ProgressBar progress = findViewById(R.id.progress);

        toolbar.setNavigationOnClickListener(v -> finish());

        btn.setOnClickListener(v -> {
            String id = etId.getText().toString().trim();
            String pass = etPass.getText().toString();

            if (id.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "សូមបំពេញឱ្យគ្រប់", Toast.LENGTH_SHORT).show();
                return;
            }

            progress.setVisibility(View.VISIBLE);
            btn.setEnabled(false);

            RetrofitClient.getApi().teacherLogin(id, pass)
                    .enqueue(new Callback<TeacherLoginResponse>() {
                        @Override
                        public void onResponse(Call<TeacherLoginResponse> c,
                                               Response<TeacherLoginResponse> r) {
                            if (isFinishing() || isDestroyed()) return;
                            progress.setVisibility(View.GONE);
                            btn.setEnabled(true);

                            TeacherLoginResponse t = r.body();
                            if (r.isSuccessful() && t != null && t.success
                                    && t.token != null && !t.token.isEmpty()
                                    && "teacher".equalsIgnoreCase(t.role)) {
                                getSharedPreferences("user", MODE_PRIVATE).edit()
                                        .clear()
                                        .putInt("id", t.id)
                                        .putString("teacher_id", t.teacherId != null ? t.teacherId : id)
                                        .putString("name", t.fullName != null ? t.fullName : "")
                                        .putString("role", "teacher")
                                        .putString("token", t.token)
                                        .commit();
                                startActivity(new Intent(TeacherLoginActivity1.this, TeacherMainActivity.class));
                                finishAffinity();
                            } else {
                                String fallback = t != null && t.message != null
                                        ? t.message
                                        : "ID ឬ Password មិនត្រឹមត្រូវ";
                                String msg = RetrofitClient.extractErrorMessage(r, fallback);
                                Toast.makeText(TeacherLoginActivity1.this, msg, Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<TeacherLoginResponse> c, Throwable t) {
                            if (isFinishing() || isDestroyed()) return;
                            progress.setVisibility(View.GONE);
                            btn.setEnabled(true);
                            Toast.makeText(TeacherLoginActivity1.this,
                                    "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}

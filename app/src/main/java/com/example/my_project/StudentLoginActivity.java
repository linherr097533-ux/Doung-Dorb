package com.example.my_project;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentLoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_login);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        TextInputEditText etStudentId = findViewById(R.id.etStudentId);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        ProgressBar progress = findViewById(R.id.progress);

        // ព្រួញថយក្រោយ
        toolbar.setNavigationOnClickListener(v -> finish());

        btnLogin.setOnClickListener(v -> {
            String studentId = etStudentId.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (studentId.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "សូមបំពេញព័ត៌មានឲ្យគ្រប់", Toast.LENGTH_SHORT).show();
                return;
            }

            progress.setVisibility(View.VISIBLE);
            btnLogin.setEnabled(false);

            RetrofitClient.getApi().studentLogin(studentId, password)
                    .enqueue(new Callback<StudentLoginResponse>() {
                        @Override
                        public void onResponse(Call<StudentLoginResponse> call,
                                               Response<StudentLoginResponse> response) {
                            progress.setVisibility(View.GONE);
                            btnLogin.setEnabled(true);

                            StudentLoginResponse res = response.body();
                            if (response.isSuccessful() && res != null) {
                                if (res.isSuccess()) {
                                    getSharedPreferences("user", Context.MODE_PRIVATE)
                                            .edit()
                                            .putInt("id", res.getId() != null ? res.getId() : 0)
                                            .putString("name", res.getFullName())
                                            .putString("role", "student")
                                            .putString("student_id", studentId)
                                            .putString("token", res.getToken())
                                            .apply();

                                    startActivity(new Intent(StudentLoginActivity.this, MainActivity.class));
                                    finishAffinity();
                                } else {
                                    Toast.makeText(StudentLoginActivity.this,
                                            res.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(StudentLoginActivity.this,
                                        "Server error: " + response.code(), Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<StudentLoginResponse> call, Throwable t) {
                            progress.setVisibility(View.GONE);
                            btnLogin.setEnabled(true);
                            Toast.makeText(StudentLoginActivity.this,
                                    "បញ្ហា network: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}
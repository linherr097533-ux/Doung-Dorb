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
        RetrofitClient.init(this);
        setContentView(R.layout.activity_student_login);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        TextInputEditText etStudentId = findViewById(R.id.etStudentId);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        ProgressBar progress = findViewById(R.id.progress);

        toolbar.setNavigationOnClickListener(v -> finish());

        btnLogin.setOnClickListener(v -> {
            String studentId = etStudentId.getText() != null ? etStudentId.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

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
                            if (isFinishing() || isDestroyed()) return;
                            progress.setVisibility(View.GONE);
                            btnLogin.setEnabled(true);

                            StudentLoginResponse res = response.body();
                            if (response.isSuccessful() && res != null && res.isSuccess()
                                    && res.getToken() != null && !res.getToken().isEmpty()
                                    && "student".equalsIgnoreCase(res.getRole())) {
                                getSharedPreferences("user", Context.MODE_PRIVATE)
                                        .edit()
                                        .clear()
                                        .putInt("id", res.getId() != null ? res.getId() : 0)
                                        .putString("name", res.getFullName() != null ? res.getFullName() : "")
                                        .putString("role", "student")
                                        .putString("student_id", res.getStudentId() != null ? res.getStudentId() : studentId)
                                        .putString("token", res.getToken())
                                        .commit();

                                startActivity(new Intent(StudentLoginActivity.this, MainActivity.class));
                                finishAffinity();
                            } else {
                                String fallback = res != null && res.getMessage() != null
                                        ? res.getMessage()
                                        : "អត្តលេខ ឬពាក្យសម្ងាត់មិនត្រឹមត្រូវ (" + response.code() + ")";
                                String msg = RetrofitClient.extractErrorMessage(response, fallback);
                                Toast.makeText(StudentLoginActivity.this, msg, Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<StudentLoginResponse> call, Throwable t) {
                            if (isFinishing() || isDestroyed()) return;
                            progress.setVisibility(View.GONE);
                            btnLogin.setEnabled(true);
                            Toast.makeText(StudentLoginActivity.this,
                                    "បញ្ហា network: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}

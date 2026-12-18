package com.example.my_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherLoginActivity1 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_login1);

        EditText etId = findViewById(R.id.etTeacherId);
        EditText etPass = findViewById(R.id.etPassword);
        Button btn = findViewById(R.id.btnLogin);

        btn.setOnClickListener(v -> {
            String id = etId.getText().toString().trim();
            String pass = etPass.getText().toString();

            if (id.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "សូមបំពេញឱ្យគ្រប់", Toast.LENGTH_SHORT).show();
                return;
            }

            // ប្តូរ getApi() ឱ្យត្រូវនឹងឈ្មោះ method ក្នុង RetrofitClient របស់អ្នក
            RetrofitClient.getApi().teacherLogin(id, pass)
                    .enqueue(new Callback<TeacherLoginResponse>() {
                        @Override
                        public void onResponse(Call<TeacherLoginResponse> c,
                                               Response<TeacherLoginResponse> r) {
                            if (r.isSuccessful() && r.body() != null && r.body().success) {
                                TeacherLoginResponse t = r.body();
                                getSharedPreferences("user", MODE_PRIVATE).edit()
                                        .putInt("id", t.id)
                                        .putString("name", t.fullName)
                                        .putString("role", "teacher")
                                        .putString("token", t.token)
                                        .apply();
                                startActivity(new Intent(TeacherLoginActivity1.this, TeacherMainActivity.class));
                                finishAffinity();
                            } else {
                                Toast.makeText(TeacherLoginActivity1.this,
                                        "ID ឬ Password មិនត្រឹមត្រូវ", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<TeacherLoginResponse> c, Throwable t) {
                            Toast.makeText(TeacherLoginActivity1.this,
                                    "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}
package com.example.my_project;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

public class LoginChioceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        android.content.SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
        String token = sp.getString("token", "").trim();
        String role = !token.isEmpty() ? sp.getString("role", "") : "";
        Class<?> home = "teacher".equals(role) ? TeacherMainActivity.class
                : "student".equals(role) ? MainActivity.class : null;
        if (home != null && Intent.ACTION_MAIN.equals(getIntent().getAction())) {
            startActivity(new Intent(this, home));
            finish();
            return;
        }
        setContentView(R.layout.activity_login_choice);

        MaterialCardView cardStudent = findViewById(R.id.cardStudent);
        MaterialCardView cardGuardian = findViewById(R.id.cardGuardian);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        cardStudent.setOnClickListener(v ->
                startActivity(new Intent(this, StudentLoginActivity.class)));

        cardGuardian.setOnClickListener(v ->
                startActivity(new Intent(this, TeacherLoginActivity1.class)));

        bottomNav.setSelectedItemId(R.id.nav_login);

        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                if (home != null) {
                    startActivity(new Intent(this, home));
                    finish();
                } else {
                    android.widget.Toast.makeText(this, "សូម Login ជាមុនសិន", android.widget.Toast.LENGTH_SHORT).show();
                }
                return home != null;
            } else if (item.getItemId() == R.id.nav_login) {
                return true;
            }
            return false;
        });
    }
}
package com.example.my_project;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;


public class TeacherMainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sp = getSharedPreferences("user", Context.MODE_PRIVATE);
        if (!"teacher".equals(sp.getString("role", ""))) {
            startActivity(new Intent(this, LoginChioceActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_teacher_main);

        ((TextView) findViewById(R.id.tvName))
                .setText("សូមស្វាគមន៍ គ្រូ " + sp.getString("name", ""));

        MaterialCardView cardAttendance = findViewById(R.id.cardAttendance);
        cardAttendance.setOnClickListener(v ->
                startActivity(new Intent(this, ClassListActivity.class)));

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            sp.edit().clear().apply();
            startActivity(new Intent(this, LoginChioceActivity.class));
            finishAffinity();
        });
    }
}
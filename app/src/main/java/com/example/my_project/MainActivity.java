
package com.example.my_project;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;

public class MainActivity extends AppCompatActivity {

    private TextView tvName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // USER LOGIN INFORMATION
        SharedPreferences sp = getSharedPreferences(
                "user",
                Context.MODE_PRIVATE
        );

        String name = sp.getString("name", "");

        // CHECK LOGIN
        if (!sp.contains("token") || !"student".equals(sp.getString("role", ""))) {
            startActivity(new Intent(
                    MainActivity.this,
                    LoginChioceActivity.class
            ));
            finish();
            return;
        }

        // STUDENT NAME
        tvName = findViewById(R.id.tvName);
        tvName.setText("សូមស្វាគមន៍ " + name);

        // CLICK NAME TO OPEN STUDENT PROFILE
        tvName.setOnClickListener(v -> openStudentProfile());

        // CREDIT PROGRESS
        int done = 0;
        int total = 120;

        CircularProgressIndicator progress =
                findViewById(R.id.progressCredit);

        TextView tvCredit =
                findViewById(R.id.tvCredit);

        progress.setMax(total);
        progress.setProgress(done);

        tvCredit.setText(done + " / " + total);

        // DASHBOARD CARDS
        MaterialCardView cardSchedule =
                findViewById(R.id.cardSchedule);

        MaterialCardView cardProgress =
                findViewById(R.id.cardProgress);

        MaterialCardView cardAttendance =
                findViewById(R.id.cardAttendance);

        MaterialCardView cardPayment =
                findViewById(R.id.cardPayment);

        cardSchedule.setOnClickListener(v ->
                openInfo("កាលវិភាគ"));

        cardProgress.setOnClickListener(v ->
                openInfo("ដំណើរការសិក្សា"));

        cardAttendance.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MyAttendanceActivity.class)));

        cardPayment.setOnClickListener(v ->
                openInfo("ការបង់ប្រាក់"));

        // BOTTOM NAVIGATION
        BottomNavigationView bottomNav =
                findViewById(R.id.bottomNav);

        bottomNav.setSelectedItemId(R.id.nav_home);

        bottomNav.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                return true;

            } else if (itemId == R.id.nav_login) {

                startActivity(new Intent(
                        MainActivity.this,
                        LoginChioceActivity.class
                ));

                return true;
            }

            return false;
        });
    }

    // OPEN STUDENT PROFILE
    private void openStudentProfile() {
        Intent intent = new Intent(
                MainActivity.this,
                StudentProfileActivity.class
        );

        startActivity(intent);
    }

    private void openInfo(String title) {
        startActivity(new Intent(this, InfoActivity.class).putExtra("title", title));
    }
}

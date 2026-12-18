package com.example.my_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;

public class StudentProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setFitsSystemWindows(true);
        box.setPadding(48, 48, 48, 48);
        SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
        add(box, "ព័ត៌មានរបស់និស្សិត", 24);
        add(box, "ឈ្មោះ៖ " + sp.getString("name", ""), 18);
        add(box, "អត្តលេខ៖ " + sp.getString("student_id", ""), 18);
        button(box, "វត្តមានរបស់ខ្ញុំ", () -> startActivity(new Intent(this, MyAttendanceActivity.class)));
        button(box, "ត្រឡប់ក្រោយ", this::finish);
        button(box, "ចាកចេញ (Logout)", () -> {
            sp.edit().clear().apply();
            startActivity(new Intent(this, LoginChioceActivity.class));
            finishAffinity();
        });
        setContentView(box);
    }

    private void add(LinearLayout box, String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setPadding(0, 16, 0, 16);
        box.addView(t);
    }

    private void button(LinearLayout box, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(v -> action.run());
        box.addView(b);
    }
}

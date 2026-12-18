package com.example.my_project;

import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class InfoActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setFitsSystemWindows(true);
        box.setPadding(48, 48, 48, 48);

        String title = getIntent().getStringExtra("title");
        String content = getIntent().getStringExtra("content");

        add(box, title != null ? title : "ព័ត៌មាន", 22);
        add(box, content != null && !content.isEmpty() ? content : "មិនទាន់មានទិន្នន័យ", 16);
        button(box, "ត្រឡប់ក្រោយ", this::finish);

        scroll.addView(box);
        setContentView(scroll);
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

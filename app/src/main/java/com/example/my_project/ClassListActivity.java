package com.example.my_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClassListActivity extends AppCompatActivity {

    private final List<ClassItem> classList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_list);
        RetrofitClient.init(this);
        ListView lv = findViewById(R.id.lvClasses);
        int teacherId = getSharedPreferences("user", MODE_PRIVATE).getInt("id", 0);

        RetrofitClient.getApi().getClasses(teacherId)
                .enqueue(new Callback<ClassesResponse>() {
                    @Override
                    public void onResponse(Call<ClassesResponse> call,
                                           Response<ClassesResponse> res) {
                        if (res.isSuccessful() && res.body() != null
                                && res.body().success && res.body().classes != null) {
                            classList.clear();
                            classList.addAll(res.body().classes);

                            List<String> names = new ArrayList<>();
                            for (ClassItem c : classList) names.add(c.name);

                            lv.setAdapter(new ArrayAdapter<>(ClassListActivity.this,
                                    android.R.layout.simple_list_item_1, names));
                        } else {
                            Toast.makeText(ClassListActivity.this,
                                    "មិនមានថ្នាក់", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ClassesResponse> call, Throwable t) {
                        Toast.makeText(ClassListActivity.this,
                                "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });

        lv.setOnItemClickListener((parent, view, position, id) -> {
            ClassItem c = classList.get(position);
            Intent i = new Intent(ClassListActivity.this, AttendanceActivity.class);
            i.putExtra("class_id", c.id);
            i.putExtra("class_name", c.name);
            startActivity(i);
        });
    }
}
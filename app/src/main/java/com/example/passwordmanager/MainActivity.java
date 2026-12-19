package com.example.passwordmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    Button btnAdd, btnLogout;
    TextView tvEmpty;
    ArrayList<Entry> entryList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listView);
        btnAdd = findViewById(R.id.btnAdd);
        btnLogout = findViewById(R.id.btnLogout);
        tvEmpty = findViewById(R.id.tvEmpty);

        entryList = new ArrayList<>();
        entryList.add(new Entry("1", "Gmail", "student@gmail.com", "sample123"));
        entryList.add(new Entry("2", "Facebook", "student_fb", "sample456"));
        entryList.add(new Entry("3", "University Portal", "12345", "sample789"));

        ArrayAdapter<Entry> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, entryList);
        listView.setAdapter(adapter);

        if (entryList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }

        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddEditActivity.class));
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Entry entry = entryList.get(position);
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            intent.putExtra("id", entry.getId());
            intent.putExtra("site", entry.getSite());
            intent.putExtra("username", entry.getUsername());
            intent.putExtra("password", entry.getPassword());
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> goToLogin());
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
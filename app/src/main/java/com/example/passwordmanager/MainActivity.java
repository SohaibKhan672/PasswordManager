package com.example.passwordmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    Button btnAdd, btnLogout;
    TextView tvEmpty;
    ArrayList<Entry> entryList;
    ArrayAdapter<Entry> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listView);
        btnAdd = findViewById(R.id.btnAdd);
        btnLogout = findViewById(R.id.btnLogout);
        tvEmpty = findViewById(R.id.tvEmpty);

        entryList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, entryList);
        listView.setAdapter(adapter);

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

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            goToLogin();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            goToLogin();
            return;
        }
        loadEntries();
    }

    private void loadEntries() {
        FirebaseHelper.passwordsRef()
                .orderBy("site")
                .get()
                .addOnSuccessListener(snapshot -> {
                    entryList.clear();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        entryList.add(new Entry(
                                doc.getId(),
                                doc.getString("site"),
                                doc.getString("username"),
                                doc.getString("password")));
                    }
                    adapter.notifyDataSetChanged();

                    if (entryList.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Could not load: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
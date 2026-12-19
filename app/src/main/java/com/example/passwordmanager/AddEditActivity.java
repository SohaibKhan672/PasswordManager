package com.example.passwordmanager;

import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

public class AddEditActivity extends AppCompatActivity {

    TextView tvHeading;
    EditText etSite, etUsername, etPassword;
    CheckBox cbShow;
    Button btnSave, btnDelete;

    String entryId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        tvHeading = findViewById(R.id.tvHeading);
        etSite = findViewById(R.id.etSite);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        cbShow = findViewById(R.id.cbShow);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        entryId = getIntent().getStringExtra("id");

        if (entryId != null) {
            tvHeading.setText("Edit Password");
            etSite.setText(getIntent().getStringExtra("site"));
            etUsername.setText(getIntent().getStringExtra("username"));
            etPassword.setText(getIntent().getStringExtra("password"));
        } else {
            btnDelete.setVisibility(View.GONE);
        }

        cbShow.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        btnSave.setOnClickListener(v -> saveEntry());
        btnDelete.setOnClickListener(v -> deleteEntry());
    }

    private void saveEntry() {
        String site = etSite.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (site.isEmpty()) {
            etSite.setError("Site name is required");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("site", site);
        data.put("username", username);
        data.put("password", password);

        btnSave.setEnabled(false);

        if (entryId == null) {
            FirebaseHelper.passwordsRef().add(data)
                    .addOnSuccessListener(doc -> {
                        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> saveFailed(e));
        } else {
            FirebaseHelper.passwordsRef().document(entryId).set(data)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> saveFailed(e));
        }
    }

    private void deleteEntry() {
        FirebaseHelper.passwordsRef().document(entryId).delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void saveFailed(Exception e) {
        btnSave.setEnabled(true);
        Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
    }
}
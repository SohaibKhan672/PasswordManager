package com.example.passwordmanager;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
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

import com.google.android.gms.tasks.Task;

import android.text.Editable;

import android.text.TextWatcher;

import androidx.core.content.ContextCompat;

public class AddEditActivity extends AppCompatActivity {

    TextView tvCancel, tvHeading, tvSiteLabel, btnCopy;
    EditText etSite, etUsername, etPassword;
    CheckBox cbShow;
    Button btnSave, btnDelete, btnRestore;
    View rowUsername, dividerUsername;

    String entryId = null;   // null means "this is a NEW item"
    String type;
    boolean isDeleted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        // binding
        tvCancel = findViewById(R.id.tvCancel);
        tvHeading = findViewById(R.id.tvHeading);
        tvSiteLabel = findViewById(R.id.tvSiteLabel);
        btnCopy = findViewById(R.id.btnCopy);
        etSite = findViewById(R.id.etSite);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        cbShow = findViewById(R.id.cbShow);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        btnRestore = findViewById(R.id.btnRestore);
        rowUsername = findViewById(R.id.rowUsername);
        dividerUsername = findViewById(R.id.dividerUsername);

        // what did the previous screen send us?
        entryId = getIntent().getStringExtra("id");
        type = getIntent().getStringExtra("type");
        if (type == null) {
            type = Entry.TYPE_ACCOUNT;
        }
        isDeleted = getIntent().getBooleanExtra("deleted", false);
        boolean isWifi = type.equals(Entry.TYPE_WIFI);

        // Wi-Fi has no username
        if (isWifi) {
            tvSiteLabel.setText("Network");
            etSite.setHint("Network name");
            rowUsername.setVisibility(View.GONE);
            dividerUsername.setVisibility(View.GONE);
            btnDelete.setText("Delete Network");
        }

        if (entryId == null) {
            // NEW
            tvHeading.setText(isWifi ? "New Wi-Fi Network" : "New Password");
            btnDelete.setVisibility(View.GONE);
        } else {
            // EXISTING
            tvHeading.setText(isWifi ? "Wi-Fi Network" : "Password");
            etSite.setText(getIntent().getStringExtra("site"));
            etUsername.setText(getIntent().getStringExtra("username"));
            etPassword.setText(getIntent().getStringExtra("password"));
        }

        // Items in Recently Deleted can only be recovered or deleted for good
        if (isDeleted) {
            tvHeading.setText("Recently Deleted");
            btnSave.setVisibility(View.GONE);
            btnRestore.setVisibility(View.VISIBLE);
            btnDelete.setText("Delete Permanently");
            etSite.setEnabled(false);
            etUsername.setEnabled(false);
            etPassword.setEnabled(false);
        }

        // show / hide the password
        cbShow.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
            etPassword.setSelection(etPassword.getText().length());   // keep cursor at the end
        });

        tvCancel.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveEntry());
        btnCopy.setOnClickListener(v -> copyPassword());

        btnDelete.setOnClickListener(v -> {
            if (isDeleted) {
                run(VaultRepository.deleteForever(entryId), "Deleted permanently");
            } else {
                run(VaultRepository.moveToDeleted(entryId), "Moved to Recently Deleted");
            }
        });

        btnRestore.setOnClickListener(v -> run(VaultRepository.restore(entryId), "Recovered"));

        setupPasswordTools();
    }

    private void saveEntry() {
        String site = etSite.getText().toString().trim();
        String username = type.equals(Entry.TYPE_WIFI) ? "" : etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (site.isEmpty()) {
            etSite.setError("Required");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Required");
            return;
        }

        Entry entry = new Entry(entryId, type, site, username, password, false, 0);
        run(VaultRepository.save(entry), "Saved");
    }

    // Runs a cloud action, shows a message, then closes this screen
    private void run(Task<Void> task, String doneMessage) {
        btnSave.setEnabled(false);   // stop double taps
        task.addOnSuccessListener(unused -> {
                    Toast.makeText(this, doneMessage, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void copyPassword() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("password", etPassword.getText().toString()));
        Toast.makeText(this, "Password copied", Toast.LENGTH_SHORT).show();
    }

    private void setupPasswordTools() {
        TextView tvStrength = findViewById(R.id.tvStrength);
        TextView btnGenerate = findViewById(R.id.btnGenerate);

        // message under the password box, updated while typing
        etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                String pw = s.toString();
                if (pw.isEmpty()) {
                    tvStrength.setText("");
                    return;
                }
                String reason = SecurityChecker.weakReason(pw);
                if (reason == null) {
                    tvStrength.setText("Looks good");
                    tvStrength.setTextColor(ContextCompat.getColor(AddEditActivity.this, R.color.ios_green));
                } else {
                    tvStrength.setText("Weak password: " + reason);
                    tvStrength.setTextColor(ContextCompat.getColor(AddEditActivity.this, R.color.ios_red));
                }
            }
        });

        // "Suggest Strong Password"
        btnGenerate.setOnClickListener(v -> {
            etPassword.setText(SecurityChecker.generate(16));
            cbShow.setChecked(true);   // show it so the user can see what was made
        });
    }
}
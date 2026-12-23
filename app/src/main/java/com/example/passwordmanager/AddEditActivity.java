package com.example.passwordmanager;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.Task;

// Detail screen. Three modes:
//   NEW  - a blank form
//   VIEW - read-only, tap a row to copy it (like the iOS Passwords app)
//   EDIT - change an existing item
public class AddEditActivity extends AppCompatActivity {

    private static final int MODE_NEW = 0;
    private static final int MODE_VIEW = 1;
    private static final int MODE_EDIT = 2;

    LinearLayout btnLeft;
    ImageView ivBack, ivEye;
    TextView tvLeft, tvRight, tvHeaderLetter, tvHeaderTitle, tvSiteLabel;
    TextView tvStrength, tvHint, tvIssue, btnGenerate;
    EditText etSite, etUsername, etPassword;
    View headerBox, cardTools, cardIssue, rowUsername, rowPassword, dividerUsername;
    Button btnDelete, btnRestore;

    String entryId, type, issue;
    boolean isDeleted, isWifi;
    String origSite = "", origUser = "", origPass = "";   // saved values (to undo an edit)
    int mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);
        Session.protectScreen(this);

        btnLeft = findViewById(R.id.btnLeft);
        ivBack = findViewById(R.id.ivBack);
        ivEye = findViewById(R.id.ivEye);
        tvLeft = findViewById(R.id.tvLeft);
        tvRight = findViewById(R.id.tvRight);
        tvHeaderLetter = findViewById(R.id.tvHeaderLetter);
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvSiteLabel = findViewById(R.id.tvSiteLabel);
        tvStrength = findViewById(R.id.tvStrength);
        tvHint = findViewById(R.id.tvHint);
        tvIssue = findViewById(R.id.tvIssue);
        btnGenerate = findViewById(R.id.btnGenerate);
        etSite = findViewById(R.id.etSite);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        headerBox = findViewById(R.id.headerBox);
        cardTools = findViewById(R.id.cardTools);
        cardIssue = findViewById(R.id.cardIssue);
        rowUsername = findViewById(R.id.rowUsername);
        rowPassword = findViewById(R.id.rowPassword);
        dividerUsername = findViewById(R.id.dividerUsername);
        btnDelete = findViewById(R.id.btnDelete);
        btnRestore = findViewById(R.id.btnRestore);

        // what did the previous screen send us?
        entryId = getIntent().getStringExtra("id");
        type = getIntent().getStringExtra("type");
        if (type == null) {
            type = Entry.TYPE_ACCOUNT;
        }
        isWifi = type.equals(Entry.TYPE_WIFI);
        isDeleted = getIntent().getBooleanExtra("deleted", false);
        issue = getIntent().getStringExtra("issue");

        if (entryId != null) {
            origSite = nonNull(getIntent().getStringExtra("site"));
            origUser = nonNull(getIntent().getStringExtra("username"));
            origPass = nonNull(getIntent().getStringExtra("password"));
        }

        // Wi-Fi has no username
        if (isWifi) {
            tvSiteLabel.setText("Network");
            etSite.setHint("Network name");
            rowUsername.setVisibility(View.GONE);
            dividerUsername.setVisibility(View.GONE);
            btnDelete.setText("Delete Network");
        }
        if (isDeleted) {
            btnDelete.setText("Delete Permanently");
        }
        if (issue != null) {
            tvIssue.setText(issue);
        }

        Ui.setupPasswordToggle(etPassword, ivEye);
        Ui.attachStrength(etPassword, tvStrength);
        fillFields();

        btnLeft.setOnClickListener(v -> {
            if (mode == MODE_EDIT) {
                fillFields();            // undo the changes
                applyMode(MODE_VIEW);
            } else {
                finish();
            }
        });

        tvRight.setOnClickListener(v -> {
            if (mode == MODE_VIEW) {
                applyMode(MODE_EDIT);
            } else {
                save();
            }
        });

        btnGenerate.setOnClickListener(v -> {
            etPassword.setText(SecurityChecker.generate(16));
            Ui.showPassword(etPassword, ivEye);   // show it, so the user can see what was made
        });

        btnDelete.setOnClickListener(v -> {
            if (isDeleted) {
                Ui.confirm(this, "Delete Permanently?",
                        "This item will be deleted forever and cannot be recovered.", "Delete",
                        () -> run(VaultRepository.deleteForever(entryId), "Deleted permanently"));
            } else {
                Ui.confirm(this, isWifi ? "Delete Network?" : "Delete Password?",
                        "It will be moved to Recently Deleted for 30 days.", "Delete",
                        () -> run(VaultRepository.moveToDeleted(entryId), "Moved to Recently Deleted"));
            }
        });

        btnRestore.setOnClickListener(v -> run(VaultRepository.restore(entryId), "Recovered"));

        applyMode(entryId == null ? MODE_NEW : MODE_VIEW);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Session.isUnlocked()) {
            Session.goToLockScreen(this);
        }
    }

    // Put the saved values into the boxes and the header
    private void fillFields() {
        etSite.setText(origSite);
        etUsername.setText(origUser);
        etPassword.setText(origPass);
        tvHeaderTitle.setText(origSite);
        Ui.setAvatar(tvHeaderLetter, origSite);
    }

    // Shows or hides things depending on the mode
    private void applyMode(int newMode) {
        mode = newMode;
        boolean editing = (mode != MODE_VIEW);
        setEditable(editing);

        if (mode == MODE_VIEW) {
            ivBack.setVisibility(View.VISIBLE);
            tvLeft.setText("Back");
            tvRight.setText("Edit");
            tvRight.setVisibility(isDeleted ? View.INVISIBLE : View.VISIBLE);
        } else {
            ivBack.setVisibility(View.GONE);
            tvLeft.setText("Cancel");
            tvRight.setText(mode == MODE_NEW ? "Add" : "Done");
            tvRight.setVisibility(View.VISIBLE);
        }

        headerBox.setVisibility(mode == MODE_NEW ? View.GONE : View.VISIBLE);
        cardTools.setVisibility(editing ? View.VISIBLE : View.GONE);
        tvStrength.setVisibility(editing ? View.VISIBLE : View.GONE);
        tvHint.setVisibility(mode == MODE_VIEW && !isDeleted ? View.VISIBLE : View.GONE);
        cardIssue.setVisibility(mode == MODE_VIEW && !isDeleted && issue != null ? View.VISIBLE : View.GONE);
        btnDelete.setVisibility(mode == MODE_NEW ? View.GONE : View.VISIBLE);
        btnRestore.setVisibility(isDeleted ? View.VISIBLE : View.GONE);
    }

    // In VIEW mode the boxes are read-only and tapping a row copies it
    private void setEditable(boolean editable) {
        EditText[] fields = {etSite, etUsername, etPassword};
        for (EditText field : fields) {
            field.setFocusable(editable);
            field.setFocusableInTouchMode(editable);
            field.setCursorVisible(editable);
            if (!editable) {
                field.clearFocus();
            }
        }

        View.OnClickListener copyUsername = null;
        View.OnClickListener copyPassword = null;
        if (!editable) {
            copyUsername = v -> Ui.copy(this, "Username", etUsername.getText().toString());
            copyPassword = v -> Ui.copy(this, "Password", etPassword.getText().toString());
        }
        rowUsername.setOnClickListener(copyUsername);
        etUsername.setOnClickListener(copyUsername);
        rowPassword.setOnClickListener(copyPassword);
        etPassword.setOnClickListener(copyPassword);
    }

    private void save() {
        String site = etSite.getText().toString().trim();
        String username = isWifi ? "" : etUsername.getText().toString().trim();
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
        tvRight.setEnabled(false);   // stop double taps

        VaultRepository.save(entry)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                    if (entryId == null) {
                        finish();
                    } else {
                        // stay on the screen, now showing the new values
                        origSite = site;
                        origUser = username;
                        origPass = password;
                        issue = null;   // will be checked again when the list reloads
                        fillFields();
                        tvRight.setEnabled(true);
                        applyMode(MODE_VIEW);
                    }
                })
                .addOnFailureListener(e -> {
                    tvRight.setEnabled(true);
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    // Runs a cloud action, shows a message, then closes this screen
    private void run(Task<Void> task, String doneMessage) {
        task.addOnSuccessListener(unused -> {
                    Toast.makeText(this, doneMessage, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private String nonNull(String s) {
        return (s == null) ? "" : s;
    }
}

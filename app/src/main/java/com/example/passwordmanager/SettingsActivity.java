package com.example.passwordmanager;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SettingsActivity extends AppCompatActivity {

    LinearLayout btnBack, rowAutoLock, rowLockNow, rowSignOut;
    TextView tvName, tvEmail, tvAutoLockValue;
    SharedPreferences prefs;

    private final String[] labels = {"Immediately", "After 1 minute", "After 5 minutes", "After 15 minutes"};
    private final long[] values = {0L, 60000L, 300000L, 900000L};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        Session.protectScreen(this);

        btnBack = findViewById(R.id.btnBack);
        rowAutoLock = findViewById(R.id.rowAutoLock);
        rowLockNow = findViewById(R.id.rowLockNow);
        rowSignOut = findViewById(R.id.rowSignOut);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvAutoLockValue = findViewById(R.id.tvAutoLockValue);

        prefs = getSharedPreferences(App.PREFS, MODE_PRIVATE);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String name = user.getDisplayName();
            tvName.setText((name == null || name.isEmpty()) ? "-" : name);
            tvEmail.setText(user.getEmail());
        }
        tvAutoLockValue.setText(labels[currentChoice()]);

        btnBack.setOnClickListener(v -> finish());
        rowAutoLock.setOnClickListener(v -> chooseAutoLock());

        rowLockNow.setOnClickListener(v -> {
            Session.lock();
            Session.goToLockScreen(this);
        });

        rowSignOut.setOnClickListener(v ->
                Ui.confirm(this, "Sign Out?",
                        "You will need your email and password to sign in again.", "Sign Out",
                        () -> {
                            Session.signOut();
                            Session.goToLockScreen(this);
                        }));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Session.isUnlocked()) {
            Session.goToLockScreen(this);
        }
    }

    // index of the saved auto-lock time in the lists above
    private int currentChoice() {
        long saved = prefs.getLong(App.KEY_AUTOLOCK, App.DEFAULT_AUTOLOCK);
        for (int i = 0; i < values.length; i++) {
            if (values[i] == saved) {
                return i;
            }
        }
        return 1;
    }

    private void chooseAutoLock() {
        new AlertDialog.Builder(this)
                .setTitle("Auto-Lock")
                .setSingleChoiceItems(labels, currentChoice(), (dialog, which) -> {
                    prefs.edit().putLong(App.KEY_AUTOLOCK, values[which]).apply();
                    tvAutoLockValue.setText(labels[which]);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

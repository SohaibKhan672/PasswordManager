package com.example.passwordmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    TextView btnLock, btnSignOut;
    TextView tvCountAccounts, tvCountWifi, tvCountSecurity, tvCountDeleted;
    ImageView btnPlus;
    EditText etSearch;
    LinearLayout tileAccounts, tileWifi, tileSecurity, tileDeleted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // binding
        btnLock = findViewById(R.id.btnLock);
        btnSignOut = findViewById(R.id.btnSignOut);
        btnPlus = findViewById(R.id.btnPlus);
        etSearch = findViewById(R.id.etSearch);
        tileAccounts = findViewById(R.id.tileAccounts);
        tileWifi = findViewById(R.id.tileWifi);
        tileSecurity = findViewById(R.id.tileSecurity);
        tileDeleted = findViewById(R.id.tileDeleted);
        tvCountAccounts = findViewById(R.id.tvCountAccounts);
        tvCountWifi = findViewById(R.id.tvCountWifi);
        tvCountSecurity = findViewById(R.id.tvCountSecurity);
        tvCountDeleted = findViewById(R.id.tvCountDeleted);

        // tiles open the list screen in different "modes"
        tileAccounts.setOnClickListener(v -> openList("accounts", null));
        tileWifi.setOnClickListener(v -> openList("wifi", null));
        tileSecurity.setOnClickListener(v -> openList("security", null));
        tileDeleted.setOnClickListener(v -> openList("deleted", null));

        // search: when the user presses the search key on the keyboard
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                openList("search", etSearch.getText().toString().trim());
                return true;
            }
            return false;
        });

        // + button: small menu
        btnPlus.setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, btnPlus);
            menu.getMenu().add(0, 1, 0, "New Password");
            menu.getMenu().add(0, 2, 1, "New Wi-Fi Network");
            menu.setOnMenuItemClickListener(item -> {
                Intent intent = new Intent(this, AddEditActivity.class);
                intent.putExtra("type", item.getItemId() == 2 ? Entry.TYPE_WIFI : Entry.TYPE_ACCOUNT);
                startActivity(intent);
                return true;
            });
            menu.show();
        });

        btnLock.setOnClickListener(v -> {
            Session.lock();
            Session.goToLogin(this);
        });

        btnSignOut.setOnClickListener(v -> {
            Session.signOut();
            Session.goToLogin(this);
        });

        // animations
        LinearLayout[] tiles = {tileAccounts, tileWifi, tileSecurity, tileDeleted};
        for (int i = 0; i < tiles.length; i++) {
            Anim.pressEffect(tiles[i]);
            Anim.fadeSlideIn(tiles[i], i);
        }
    }

    // Runs every time we come back to this screen
    @Override
    protected void onResume() {
        super.onResume();

        if (!Session.isUnlocked()) {
            Session.goToLogin(this);
            return;
        }
        etSearch.setText("");
        loadCounts();
    }

    private void loadCounts() {
        VaultRepository.load(new VaultRepository.LoadCallback() {
            @Override
            public void onLoaded(ArrayList<Entry> all) {
                int accounts = 0, wifi = 0, security = 0, deleted = 0;

                for (Entry e : all) {
                    if (e.isDeleted()) {
                        deleted++;
                        continue;
                    }
                    if (e.getType().equals(Entry.TYPE_WIFI)) {
                        wifi++;
                    } else {
                        accounts++;
                    }
                    if (e.getIssue() != null) {
                        security++;
                    }
                }

                tvCountAccounts.setText(String.valueOf(accounts));
                tvCountWifi.setText(String.valueOf(wifi));
                tvCountSecurity.setText(String.valueOf(security));
                tvCountDeleted.setText(String.valueOf(deleted));

                // red number when there are security problems
                int color = (security > 0) ? R.color.ios_red : R.color.ios_label;
                tvCountSecurity.setTextColor(ContextCompat.getColor(HomeActivity.this, color));
            }

            @Override
            public void onError(String message) {
                Toast.makeText(HomeActivity.this, "Could not load: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openList(String mode, String query) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("mode", mode);
        intent.putExtra("query", query);
        startActivity(intent);
    }
}
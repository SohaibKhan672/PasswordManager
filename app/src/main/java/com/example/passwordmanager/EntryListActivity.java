package com.example.passwordmanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// One list screen used for five modes: accounts, wifi, security, deleted, search
public class EntryListActivity extends AppCompatActivity {

    LinearLayout btnBack;
    ImageView btnAdd;
    TextView tvTitle, tvEmpty;
    EditText etSearch;
    ListView listView;

    String mode;
    ArrayList<Entry> allEntries = new ArrayList<>();   // everything from the cloud
    ArrayList<Entry> shown = new ArrayList<>();        // what this screen shows
    EntryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entry_list);
        Session.protectScreen(this);

        btnBack = findViewById(R.id.btnBack);
        btnAdd = findViewById(R.id.btnAdd);
        tvTitle = findViewById(R.id.tvTitle);
        tvEmpty = findViewById(R.id.tvEmpty);
        etSearch = findViewById(R.id.etSearch);
        listView = findViewById(R.id.listView);

        mode = getIntent().getStringExtra("mode");
        if (mode == null) {
            mode = "accounts";
        }

        tvTitle.setText(titleForMode());

        // "+" only makes sense for Passwords and Wi-Fi
        if (!mode.equals("accounts") && !mode.equals("wifi")) {
            btnAdd.setVisibility(View.GONE);
        }

        adapter = new EntryAdapter(this, shown, mode.equals("security"));
        listView.setAdapter(adapter);

        // search text sent from the Home screen
        String startQuery = getIntent().getStringExtra("query");
        if (startQuery != null) {
            etSearch.setText(startQuery);
        }

        btnBack.setOnClickListener(v -> finish());
        btnAdd.setOnClickListener(v -> openEditor(null));
        listView.setOnItemClickListener((parent, view, position, id) -> openEditor(shown.get(position)));

        // filter the list while typing
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                applyFilter();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!Session.isUnlocked()) {
            Session.goToLockScreen(this);
            return;
        }

        VaultRepository.load(new VaultRepository.LoadCallback() {
            @Override
            public void onLoaded(ArrayList<Entry> all) {
                allEntries.clear();
                allEntries.addAll(all);
                applyFilter();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(EntryListActivity.this, "Could not load: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    // Picks which entries belong on this screen, and applies the search text
    private void applyFilter() {
        String q = etSearch.getText().toString().trim().toLowerCase();

        shown.clear();
        for (Entry e : allEntries) {
            boolean belongs;
            switch (mode) {
                case "accounts":
                    belongs = !e.isDeleted() && e.getType().equals(Entry.TYPE_ACCOUNT);
                    break;
                case "wifi":
                    belongs = !e.isDeleted() && e.getType().equals(Entry.TYPE_WIFI);
                    break;
                case "security":
                    belongs = !e.isDeleted() && e.getIssue() != null;
                    break;
                case "deleted":
                    belongs = e.isDeleted();
                    break;
                default:   // "search"
                    belongs = !e.isDeleted();
                    break;
            }

            boolean matches = q.isEmpty()
                    || e.getSite().toLowerCase().contains(q)
                    || e.getUsername().toLowerCase().contains(q);

            if (belongs && matches) {
                shown.add(e);
            }
        }
        adapter.notifyDataSetChanged();

        tvEmpty.setText(emptyTextForMode());
        tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openEditor(Entry e) {
        Intent intent = new Intent(this, AddEditActivity.class);
        if (e == null) {
            // new item: the type depends on which list we are on
            intent.putExtra("type", mode.equals("wifi") ? Entry.TYPE_WIFI : Entry.TYPE_ACCOUNT);
        } else {
            intent.putExtra("id", e.getId());
            intent.putExtra("type", e.getType());
            intent.putExtra("site", e.getSite());
            intent.putExtra("username", e.getUsername());
            intent.putExtra("password", e.getPassword());
            intent.putExtra("deleted", e.isDeleted());
            intent.putExtra("issue", e.getIssue());
        }
        startActivity(intent);
    }

    private String titleForMode() {
        switch (mode) {
            case "accounts": return "Passwords";
            case "wifi": return "Wi-Fi";
            case "security": return "Security";
            case "deleted": return "Recently Deleted";
            default: return "Search";
        }
    }

    private String emptyTextForMode() {
        switch (mode) {
            case "accounts": return "No Passwords";
            case "wifi": return "No Wi-Fi Networks";
            case "security": return "No security problems found";
            case "deleted": return "Nothing Recently Deleted";
            default: return "No Results";
        }
    }
}

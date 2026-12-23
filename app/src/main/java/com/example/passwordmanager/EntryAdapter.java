package com.example.passwordmanager;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

// Draws one row of the list: colored letter icon, name, username, warning, chevron
public class EntryAdapter extends ArrayAdapter<Entry> {

    private final boolean showIssueText;   // true on the Security screen

    public EntryAdapter(Context context, ArrayList<Entry> list, boolean showIssueText) {
        super(context, 0, list);
        this.showIssueText = showIssueText;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_entry, parent, false);
        }

        Entry e = getItem(position);

        TextView tvLetter = convertView.findViewById(R.id.tvLetter);
        TextView tvTitle = convertView.findViewById(R.id.tvTitle);
        TextView tvSubtitle = convertView.findViewById(R.id.tvSubtitle);
        ImageView ivWarning = convertView.findViewById(R.id.ivWarning);

        Ui.setAvatar(tvLetter, e.getSite());
        tvTitle.setText(e.getSite());

        boolean hasIssue = e.getIssue() != null;
        ivWarning.setVisibility(hasIssue ? View.VISIBLE : View.GONE);

        if (showIssueText && hasIssue) {
            tvSubtitle.setText(e.getIssue());
            tvSubtitle.setTextColor(ContextCompat.getColor(getContext(), R.color.ios_red));
        } else {
            String sub = e.getType().equals(Entry.TYPE_WIFI) ? "Wi-Fi network" : e.getUsername();
            tvSubtitle.setText(sub);
            tvSubtitle.setTextColor(ContextCompat.getColor(getContext(), R.color.ios_gray));
        }
        return convertView;
    }
}

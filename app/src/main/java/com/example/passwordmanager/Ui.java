package com.example.passwordmanager;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

// Small helpers used by many screens
public class Ui {

    // iOS system colors used for the letter icons in lists
    private static final int[] AVATAR_COLORS = {
            0xFF007AFF, 0xFF34C759, 0xFFFF9500, 0xFFFF3B30,
            0xFF5856D6, 0xFF30B0C7, 0xFFFF2D55, 0xFFAF52DE};

    // Same name -> same color, always
    public static int avatarColor(String text) {
        int index = Math.abs(text.toLowerCase().hashCode() % AVATAR_COLORS.length);
        return AVATAR_COLORS[index];
    }

    // The rounded colored square with the first letter (like website icons in iOS)
    public static void setAvatar(TextView view, String name) {
        view.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        Drawable background = view.getBackground().mutate();
        background.setTint(avatarColor(name));
    }

    // Eye icon: tap to show or hide the password in a field
    public static void setupPasswordToggle(EditText field, ImageView eye) {
        eye.setOnClickListener(v -> {
            boolean hidden = field.getTransformationMethod() instanceof PasswordTransformationMethod;
            if (hidden) {
                showPassword(field, eye);
            } else {
                field.setTransformationMethod(PasswordTransformationMethod.getInstance());
                eye.setImageResource(R.drawable.ic_eye);
                field.setSelection(field.getText().length());
            }
        });
    }

    public static void showPassword(EditText field, ImageView eye) {
        field.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
        eye.setImageResource(R.drawable.ic_eye_off);
        field.setSelection(field.getText().length());
    }

    // Button looks "busy" while we wait for the internet
    public static void setBusy(TextView button, boolean busy, String busyText, String idleText) {
        button.setEnabled(!busy);
        button.setAlpha(busy ? 0.5f : 1f);
        button.setText(busy ? busyText : idleText);
    }

    public static void showError(TextView label, String message) {
        label.setText(message);
        label.setTextColor(ContextCompat.getColor(label.getContext(), R.color.ios_red));
        label.setVisibility(View.VISIBLE);
    }

    public static void showSuccess(TextView label, String message) {
        label.setText(message);
        label.setTextColor(ContextCompat.getColor(label.getContext(), R.color.ios_green));
        label.setVisibility(View.VISIBLE);
    }

    public static void hide(TextView label) {
        label.setVisibility(View.GONE);
    }

    // Live message under a password box: "Looks good" or "Weak password: too short"
    public static void attachStrength(EditText field, TextView label) {
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                String password = s.toString();
                if (password.isEmpty()) {
                    label.setText("");
                    return;
                }
                String reason = SecurityChecker.weakReason(password);
                if (reason == null) {
                    label.setText("Looks good");
                    label.setTextColor(ContextCompat.getColor(label.getContext(), R.color.ios_green));
                } else {
                    label.setText("Weak password: " + reason);
                    label.setTextColor(ContextCompat.getColor(label.getContext(), R.color.ios_red));
                }
            }
        });
    }

    public static void hideKeyboard(Activity activity) {
        View focused = activity.getCurrentFocus();
        if (focused != null) {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
        }
    }

    // Copies text. On Android 13+ the content is marked "sensitive" so it is hidden in the preview.
    public static void copy(Context context, String label, String text) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(label, text);
        if (Build.VERSION.SDK_INT >= 33) {
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
            clip.getDescription().setExtras(extras);
        }
        clipboard.setPrimaryClip(clip);
        Toast.makeText(context, label + " copied", Toast.LENGTH_SHORT).show();
    }

    // iOS-style "Are you sure?" dialog
    public static void confirm(Context context, String title, String message,
                               String actionLabel, Runnable onYes) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(actionLabel, (dialog, which) -> onYes.run())
                .show();
    }
}

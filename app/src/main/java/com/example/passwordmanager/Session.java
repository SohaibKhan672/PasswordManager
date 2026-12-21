package com.example.passwordmanager;

import android.app.Activity;
import android.content.Intent;

import com.google.firebase.auth.FirebaseAuth;

public class Session {

    // True when the user may see the vault
    public static boolean isUnlocked() {
        return FirebaseAuth.getInstance().getCurrentUser() != null;
    }

    // Commit 8 will clear the encryption key here
    public static void lock() {
    }

    public static void signOut() {
        lock();
        FirebaseAuth.getInstance().signOut();
    }

    public static void goToLogin(Activity activity) {
        Intent intent = new Intent(activity, LoginActivity.class);
        // clear old screens so the Back button cannot return to the vault
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
    }
}
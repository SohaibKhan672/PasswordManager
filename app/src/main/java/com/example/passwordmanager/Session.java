package com.example.passwordmanager;

import android.app.Activity;
import android.content.Intent;

import com.google.firebase.auth.FirebaseAuth;

public class Session {

    // The user must be signed in AND the encryption key must be in memory
    public static boolean isUnlocked() {
        return FirebaseAuth.getInstance().getCurrentUser() != null && CryptoHelper.isUnlocked();
    }

    // Forget the key. The user must type the password again.
    public static void lock() {
        CryptoHelper.lock();
    }

    public static void signOut() {
        lock();
        FirebaseAuth.getInstance().signOut();
    }

    public static void goToLogin(Activity activity) {
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
    }
}
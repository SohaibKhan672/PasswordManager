package com.example.passwordmanager;

import android.app.Activity;
import android.content.Intent;
import android.view.WindowManager;

import com.google.firebase.auth.FirebaseAuth;

// Who is signed in, and is the vault unlocked?
//
//  signed out ----sign in----> signed in but LOCKED ----master password----> UNLOCKED
public class Session {

    // Set to true to hide the app in the recent-apps list and block screenshots
    public static final boolean BLOCK_SCREENSHOTS = false;

    public static boolean isSignedIn() {
        return FirebaseAuth.getInstance().getCurrentUser() != null;
    }

    // Signed in AND the encryption key is in memory
    public static boolean isUnlocked() {
        return isSignedIn() && CryptoHelper.isUnlocked();
    }

    // Forget the key. The user must type the master password again.
    public static void lock() {
        CryptoHelper.lock();
    }

    public static void signOut() {
        CryptoHelper.lock();
        FirebaseAuth.getInstance().signOut();
    }

    // Signed in -> Unlock screen. Signed out -> Sign In screen.
    public static void goToLockScreen(Activity activity) {
        Class<?> target = isSignedIn() ? UnlockActivity.class : SignInActivity.class;
        Intent intent = new Intent(activity, target);
        // clear old screens so the Back button cannot return into the vault
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
    }

    public static void goHome(Activity activity) {
        Intent intent = new Intent(activity, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
    }

    // Call in onCreate of screens that show passwords
    public static void protectScreen(Activity activity) {
        if (BLOCK_SCREENSHOTS) {
            activity.getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE);
        }
    }
}

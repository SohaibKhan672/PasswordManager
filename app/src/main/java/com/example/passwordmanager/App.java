package com.example.passwordmanager;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.SystemClock;

// Runs once when the app process starts.
// Job: lock the vault automatically when the app has been in the background for too long.
public class App extends Application {

    public static final String PREFS = "settings";
    public static final String KEY_AUTOLOCK = "autolock_ms";
    public static final long DEFAULT_AUTOLOCK = 60000L;   // 1 minute

    private int startedCount = 0;      // how many of our screens are visible
    private long backgroundAt = 0;     // when the app went to the background

    @Override
    public void onCreate() {
        super.onCreate();

        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {

            @Override
            public void onActivityStarted(Activity activity) {
                if (startedCount == 0) {
                    // the app just came back to the foreground
                    if (backgroundAt > 0) {
                        long away = SystemClock.elapsedRealtime() - backgroundAt;
                        long limit = getSharedPreferences(PREFS, MODE_PRIVATE)
                                .getLong(KEY_AUTOLOCK, DEFAULT_AUTOLOCK);
                        if (away >= limit) {
                            CryptoHelper.lock();   // the screens notice this in onResume
                        }
                    }
                    backgroundAt = 0;
                }
                startedCount++;
            }

            @Override
            public void onActivityStopped(Activity activity) {
                startedCount--;
                // rotating the phone also stops/starts a screen, so ignore that case
                if (startedCount == 0 && !activity.isChangingConfigurations()) {
                    backgroundAt = SystemClock.elapsedRealtime();
                }
            }

            @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) { }
            @Override public void onActivityResumed(Activity activity) { }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
    }
}

package com.example.passwordmanager;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;

// Three small animations
public class Anim {

    // Slides a view up and fades it in. "index" makes tiles appear one after another.
    public static void fadeSlideIn(View v, int index) {
        v.setAlpha(0f);
        v.setTranslationY(60f);
        v.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * 70L)
                .setDuration(350)
                .start();
    }

    // Shrinks the view a little while the finger is on it
    @SuppressLint("ClickableViewAccessibility")
    public static void pressEffect(View v) {
        v.setOnTouchListener((view, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(100).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                    break;
            }
            return false;   // false = the normal click still works
        });
    }

    // Wiggles a view left and right (wrong password)
    public static void shake(View v) {
        ObjectAnimator.ofFloat(v, "translationX", 0, 25, -25, 18, -18, 8, -8, 0)
                .setDuration(450)
                .start();
    }
}

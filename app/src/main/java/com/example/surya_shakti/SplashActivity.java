// FILE: SplashActivity.java
package com.example.surya_shakti;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView ivSun = findViewById(R.id.ivSun);
        TextView tvAppName = findViewById(R.id.tvAppName);
        TextView tvTagline = findViewById(R.id.tvTagline);

        // Initial state
        ivSun.setAlpha(0f);
        ivSun.setScaleX(0.3f);
        ivSun.setScaleY(0.3f);
        tvAppName.setAlpha(0f);
        tvAppName.setTranslationY(100f);
        tvTagline.setAlpha(0f);

        // Sun animation: scale up + fade in with rotation
        ObjectAnimator sunAlpha = ObjectAnimator.ofFloat(ivSun, View.ALPHA, 0f, 1f);
        ObjectAnimator sunScaleX = ObjectAnimator.ofFloat(ivSun, View.SCALE_X, 0.3f, 1f);
        ObjectAnimator sunScaleY = ObjectAnimator.ofFloat(ivSun, View.SCALE_Y, 0.3f, 1f);
        ObjectAnimator sunRotation = ObjectAnimator.ofFloat(ivSun, View.ROTATION, 0f, 360f);

        AnimatorSet sunSet = new AnimatorSet();
        sunSet.playTogether(sunAlpha, sunScaleX, sunScaleY, sunRotation);
        sunSet.setDuration(1000);
        sunSet.setInterpolator(new AccelerateDecelerateInterpolator());
        sunSet.start();

        // App name animation: slide up + fade in (delayed 500ms)
        ObjectAnimator nameAlpha = ObjectAnimator.ofFloat(tvAppName, View.ALPHA, 0f, 1f);
        ObjectAnimator nameTransY = ObjectAnimator.ofFloat(tvAppName, View.TRANSLATION_Y, 100f, 0f);

        AnimatorSet nameSet = new AnimatorSet();
        nameSet.playTogether(nameAlpha, nameTransY);
        nameSet.setDuration(700);
        nameSet.setStartDelay(500);
        nameSet.setInterpolator(new AccelerateDecelerateInterpolator());
        nameSet.start();

        // Tagline animation: fade in (delayed 800ms after name)
        ObjectAnimator tagAlpha = ObjectAnimator.ofFloat(tvTagline, View.ALPHA, 0f, 1f);
        tagAlpha.setDuration(500);
        tagAlpha.setStartDelay(1200);
        tagAlpha.start();

        // Navigate to MainActivity after 2 seconds
        ivSun.postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 2000);
    }
}

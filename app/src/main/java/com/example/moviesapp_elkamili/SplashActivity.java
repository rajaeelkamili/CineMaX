package com.example.moviesapp_elkamili;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.wrap(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        TextView tvLogo    = findViewById(R.id.tvSplashLogo);
        TextView tvTagline = findViewById(R.id.tvSplashTagline);

        // Animation fade + scale
        tvLogo.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.fade_scale_in));
        tvTagline.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.slide_in_bottom));

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // ✅ Rediriger selon l'état de connexion
            Class<?> destination = AppwriteService.isLoggedIn(this)
                    ? MainActivity.class
                    : LoginActivity.class;
            startActivity(new Intent(this, destination));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2500);
    }
}
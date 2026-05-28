package com.example.moviesapp_elkamili;

import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseActivity extends AppCompatActivity {

    // Appeler après setContentView dans chaque activité fille
    protected void setupBottomNav(String activeTab) {
        View navHome      = findViewById(R.id.navHome);
        View navFavorites = findViewById(R.id.navFavorites);
        View navHistory   = findViewById(R.id.navHistory);
        View navSettings  = findViewById(R.id.navSettings);

        if (navHome == null) return; // bottom_nav pas inclus

        // Highlight l'onglet actif
        highlightTab(navHome,      activeTab.equals("home"));
        highlightTab(navFavorites, activeTab.equals("favorites"));
        highlightTab(navHistory,   activeTab.equals("history"));
        highlightTab(navSettings,  activeTab.equals("settings"));

        // Navigation
        navHome.setOnClickListener(v -> {
            if (!activeTab.equals("home")) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }
        });

        navFavorites.setOnClickListener(v -> {
            if (!activeTab.equals("favorites")) {
                Intent i = new Intent(this, FavoritesActivity.class);
                i.putExtra("mode", "favorites");
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                if (!activeTab.equals("home")) finish();
            }
        });

        navHistory.setOnClickListener(v -> {
            if (!activeTab.equals("history")) {
                Intent i = new Intent(this, FavoritesActivity.class);
                i.putExtra("mode", "history");
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                if (!activeTab.equals("home")) finish();
            }
        });

        navSettings.setOnClickListener(v -> {
            if (!activeTab.equals("settings")) {
                startActivity(new Intent(this, SettingsActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                if (!activeTab.equals("home")) finish();
            }
        });
    }

    private void highlightTab(View tab, boolean isActive) {
        if (!(tab instanceof LinearLayout)) return;
        LinearLayout layout = (LinearLayout) tab;

        // Changer couleur de tous les TextViews enfants
        for (int i = 0; i < layout.getChildCount(); i++) {
            View child = layout.getChildAt(i);
            if (child instanceof TextView) {
                ((TextView) child).setTextColor(isActive
                        ? 0xFFE50914   // accent_red
                        : 0xFFB3B3B3); // text_secondary
            }
        }

        // Ajouter/retirer l'indicateur rouge en bas
        View indicator = layout.findViewWithTag("indicator");
        if (isActive && indicator == null) {
            View dot = new View(this);
            dot.setTag("indicator");
            dot.setBackgroundColor(0xFFE50914);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(20, 3);
            params.topMargin = 3;
            layout.addView(dot, params);
        } else if (!isActive && indicator != null) {
            layout.removeView(indicator);
        }
    }

    @Override
    protected void attachBaseContext(android.content.Context newBase) {
        super.attachBaseContext(LanguageManager.wrap(newBase));
    }

}
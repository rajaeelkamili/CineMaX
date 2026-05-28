package com.example.moviesapp_elkamili;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        setupBottomNav("settings");

        RadioGroup  rgLang  = findViewById(R.id.rgLanguage);
        RadioButton rbFr    = findViewById(R.id.rbFr);
        RadioButton rbEn    = findViewById(R.id.rbEn);
        RadioButton rbAr    = findViewById(R.id.rbAr);
        Button      btnSave = findViewById(R.id.btnSaveLang);
        Button      btnLogout = findViewById(R.id.btnLogout);

        // Sélectionner la langue actuelle
        String current = LanguageManager.getSavedLang(this);
        switch (current) {
            case "en": rbEn.setChecked(true); break;
            case "ar": rbAr.setChecked(true); break;
            case "fr": rbFr.setChecked(true); break;
            default:   rbEn.setChecked(true); break;
        }

        // Changement de langue
        btnSave.setOnClickListener(v -> {
            int checkedId = rgLang.getCheckedRadioButtonId();
            String lang = "en";
            if (checkedId == R.id.rbFr)      lang = "fr";
            else if (checkedId == R.id.rbAr) lang = "ar";

            LanguageManager.setLang(this, lang);

            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Déconnexion
        btnLogout.setOnClickListener(v -> {
            AppwriteService.logout(this);

            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finishAffinity();
        });
    }
}
package com.example.moviesapp_elkamili;

import android.content.Context;
import android.content.res.Configuration;
import java.util.Locale;

public class LanguageManager {

    private static final String PREFS = "lang_prefs";
    private static final String KEY   = "language";

    // Noms unifiés — plus de confusion getSavedLang vs getLanguage
    public static String getSavedLang(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY, "en"); // anglais par défaut
    }

    public static void setLang(Context ctx, String langCode) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, langCode).apply();
    }

    public static Context wrap(Context ctx) {
        String lang   = getSavedLang(ctx);
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration config = new Configuration(ctx.getResources().getConfiguration());
        config.setLocale(locale);
        return ctx.createConfigurationContext(config);
    }

    public static String getTmdbLanguage(Context ctx) {
        switch (getSavedLang(ctx)) {
            case "fr": return "fr-FR";
            case "ar": return "ar-SA";
            case "es": return "es-ES";
            default:   return "en-US";
        }
    }
}
package com.example.moviesapp_elkamili;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FavoritesManager {

    private static final String PREFS_NAME = "favorites_prefs";
    private static final String KEY_FAVS   = "favorites_list";
    private static final String KEY_HIST   = "history_list";

    // ── Favoris ──────────────────────────────────────────────
    public static void addFavorite(Context ctx, MyMovieData movie) {
        List<MyMovieData> favs = getFavorites(ctx);
        for (MyMovieData m : favs)
            if (m.getMovieId() == movie.getMovieId()) return; // déjà dans favoris
        favs.add(movie);
        save(ctx, KEY_FAVS, favs);
    }

    public static void removeFavorite(Context ctx, int movieId) {
        List<MyMovieData> favs = getFavorites(ctx);
        favs.removeIf(m -> m.getMovieId() == movieId);
        save(ctx, KEY_FAVS, favs);
    }

    public static boolean isFavorite(Context ctx, int movieId) {
        for (MyMovieData m : getFavorites(ctx))
            if (m.getMovieId() == movieId) return true;
        return false;
    }

    public static List<MyMovieData> getFavorites(Context ctx) {
        return load(ctx, KEY_FAVS);
    }

    // ── Historique ────────────────────────────────────────────
    public static void addToHistory(Context ctx, MyMovieData movie) {
        List<MyMovieData> hist = getHistory(ctx);
        hist.removeIf(m -> m.getMovieId() == movie.getMovieId()); // évite doublons
        hist.add(0, movie); // dernier vu en premier
        if (hist.size() > 30) hist = hist.subList(0, 30); // garde 30 max
        save(ctx, KEY_HIST, hist);
    }

    public static List<MyMovieData> getHistory(Context ctx) {
        return load(ctx, KEY_HIST);
    }

    public static void clearHistory(Context ctx) {
        save(ctx, KEY_HIST, new ArrayList<>());
    }

    // ── Helpers privés ────────────────────────────────────────
    private static String userKey(Context ctx, String baseKey) {
        String email = AppwriteService.getUserEmail(ctx);
        // on utilise l'email comme clé unique par user
        return baseKey + "_" + email.replace("@", "_").replace(".", "_");
    }

    private static void save(Context ctx, String key, List<MyMovieData> list) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(userKey(ctx, key), new Gson().toJson(list)).apply();
    }

    private static List<MyMovieData> load(Context ctx, String key) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(userKey(ctx, key), null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<MyMovieData>>(){}.getType();
        List<MyMovieData> list = new Gson().fromJson(json, type);
        return list != null ? list : new ArrayList<>();
    }
}
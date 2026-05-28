package com.example.moviesapp_elkamili;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * FilterActivity — Filtres avancés pour la liste de films
 * Fonctionnalités :
 *  - Filtre par note minimale (SeekBar 0-10)
 *  - Filtre par année minimale (SeekBar 1950-2025)
 *  - Filtre Contenu Adulte +18 (CheckBox — masquer ou afficher)
 *  - Filtre par genres (CheckBox multiples)
 *  - Tri : Par popularité / Note / Année / Titre A-Z
 *  - Sauvegarde des préférences dans SharedPreferences
 */
public class FilterActivity extends AppCompatActivity {

    public static final String PREFS_FILTER    = "filter_prefs";
    public static final String KEY_MIN_RATING  = "min_rating";
    public static final String KEY_MIN_YEAR    = "min_year";
    public static final String KEY_HIDE_ADULT  = "hide_adult";
    public static final String KEY_SORT        = "sort_by";  // popularity/rating/year/title
    // Genres TMDB IDs
    public static final String KEY_GENRE_ACTION  = "genre_28";
    public static final String KEY_GENRE_COMEDY  = "genre_35";
    public static final String KEY_GENRE_DRAMA   = "genre_18";
    public static final String KEY_GENRE_HORROR  = "genre_27";
    public static final String KEY_GENRE_SCIFI   = "genre_878";
    public static final String KEY_GENRE_ROMANCE = "genre_10749";
    public static final String KEY_GENRE_ANIM    = "genre_16";
    public static final String KEY_GENRE_THRILLER= "genre_53";
    public static final String KEY_GENRE_DOCU    = "genre_99";
    public static final String KEY_GENRE_FANTASY = "genre_14";

    private SeekBar  seekRating, seekYear;
    private TextView tvRatingValue, tvYearValue;
    private CheckBox cbHideAdult;
    private CheckBox cbAction, cbComedy, cbDrama, cbHorror, cbScifi,
                     cbRomance, cbAnimation, cbThriller, cbDocu, cbFantasy;
    private Button   btnSortPop, btnSortRating, btnSortYear, btnSortTitle;
    private Button   btnApply, btnReset;
    private String   selectedSort = "popularity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter);

        // Bind views
        seekRating   = findViewById(R.id.seekRating);
        seekYear     = findViewById(R.id.seekYear);
        tvRatingValue= findViewById(R.id.tvRatingValue);
        tvYearValue  = findViewById(R.id.tvYearValue);
        cbHideAdult  = findViewById(R.id.cbHideAdult);

        cbAction    = findViewById(R.id.cbAction);
        cbComedy    = findViewById(R.id.cbComedy);
        cbDrama     = findViewById(R.id.cbDrama);
        cbHorror    = findViewById(R.id.cbHorror);
        cbScifi     = findViewById(R.id.cbScifi);
        cbRomance   = findViewById(R.id.cbRomance);
        cbAnimation = findViewById(R.id.cbAnimation);
        cbThriller  = findViewById(R.id.cbThriller);
        cbDocu      = findViewById(R.id.cbDocu);
        cbFantasy   = findViewById(R.id.cbFantasy);

        btnSortPop   = findViewById(R.id.btnSortPopularity);
        btnSortRating= findViewById(R.id.btnSortRating);
        btnSortYear  = findViewById(R.id.btnSortYear);
        btnSortTitle = findViewById(R.id.btnSortTitle);

        btnApply = findViewById(R.id.btnApplyFilters);
        btnReset = findViewById(R.id.btnResetFilters);

        // Charger les filtres sauvegardés
        loadSavedFilters();

        // SeekBar note : 0 → 10
        seekRating.setMax(100); // × 0.1 pour avoir 0.0 - 10.0
        seekRating.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                tvRatingValue.setText(String.format("⭐ Note min : %.1f", progress / 10.0));
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        // SeekBar année : 1950 → 2025
        seekYear.setMax(75); // 1950 + progress = année
        seekYear.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                tvYearValue.setText("📅 Année min : " + (1950 + progress));
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        // Boutons de tri
        btnSortPop.setOnClickListener(v -> setSort("popularity"));
        btnSortRating.setOnClickListener(v -> setSort("rating"));
        btnSortYear.setOnClickListener(v -> setSort("year"));
        btnSortTitle.setOnClickListener(v -> setSort("title"));

        // Appliquer
        btnApply.setOnClickListener(v -> applyFilters());

        // Reset
        btnReset.setOnClickListener(v -> resetFilters());


        // Bouton retour
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());    }

    private void setSort(String sort) {
        selectedSort = sort;
        btnSortPop.setBackgroundResource(   "popularity".equals(sort) ? R.drawable.button_primary_bg : R.drawable.icon_bg);
        btnSortRating.setBackgroundResource("rating".equals(sort)     ? R.drawable.button_primary_bg : R.drawable.icon_bg);
        btnSortYear.setBackgroundResource(  "year".equals(sort)       ? R.drawable.button_primary_bg : R.drawable.icon_bg);
        btnSortTitle.setBackgroundResource( "title".equals(sort)      ? R.drawable.button_primary_bg : R.drawable.icon_bg);
        btnSortPop.setTextColor(   "popularity".equals(sort) ? 0xFFFFFFFF : 0xFFB3B3B3);
        btnSortRating.setTextColor("rating".equals(sort)     ? 0xFFFFFFFF : 0xFFB3B3B3);
        btnSortYear.setTextColor(  "year".equals(sort)       ? 0xFFFFFFFF : 0xFFB3B3B3);
        btnSortTitle.setTextColor( "title".equals(sort)      ? 0xFFFFFFFF : 0xFFB3B3B3);
    }

    private void applyFilters() {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_FILTER, MODE_PRIVATE).edit();

        float minRating = seekRating.getProgress() / 10.0f;
        int   minYear   = 1950 + seekYear.getProgress();

        editor.putFloat(KEY_MIN_RATING, minRating);
        editor.putInt  (KEY_MIN_YEAR, minYear);
        editor.putBoolean(KEY_HIDE_ADULT, cbHideAdult.isChecked());
        editor.putString(KEY_SORT, selectedSort);

        // Genres
        editor.putBoolean(KEY_GENRE_ACTION,   cbAction.isChecked());
        editor.putBoolean(KEY_GENRE_COMEDY,   cbComedy.isChecked());
        editor.putBoolean(KEY_GENRE_DRAMA,    cbDrama.isChecked());
        editor.putBoolean(KEY_GENRE_HORROR,   cbHorror.isChecked());
        editor.putBoolean(KEY_GENRE_SCIFI,    cbScifi.isChecked());
        editor.putBoolean(KEY_GENRE_ROMANCE,  cbRomance.isChecked());
        editor.putBoolean(KEY_GENRE_ANIM,     cbAnimation.isChecked());
        editor.putBoolean(KEY_GENRE_THRILLER, cbThriller.isChecked());
        editor.putBoolean(KEY_GENRE_DOCU,     cbDocu.isChecked());
        editor.putBoolean(KEY_GENRE_FANTASY,  cbFantasy.isChecked());

        editor.apply();

        Toast.makeText(this, "✅ Filtres appliqués !", Toast.LENGTH_SHORT).show();

        // Retourner vers MainActivity avec flag pour recharger
        Intent result = new Intent();
        result.putExtra("filtersChanged", true);
        setResult(RESULT_OK, result);
        finish();
    }

    private void resetFilters() {
        seekRating.setProgress(0);
        seekYear.setProgress(0);
        cbHideAdult.setChecked(true);   // Par défaut : masquer +18
        setSort("popularity");
        cbAction.setChecked(false);
        cbComedy.setChecked(false);
        cbDrama.setChecked(false);
        cbHorror.setChecked(false);
        cbScifi.setChecked(false);
        cbRomance.setChecked(false);
        cbAnimation.setChecked(false);
        cbThriller.setChecked(false);
        cbDocu.setChecked(false);
        cbFantasy.setChecked(false);
        // Sauvegarder reset
        getSharedPreferences(PREFS_FILTER, MODE_PRIVATE).edit().clear().apply();
        Toast.makeText(this, "🔄 Filtres réinitialisés", Toast.LENGTH_SHORT).show();
    }

    private void loadSavedFilters() {
        SharedPreferences prefs = getSharedPreferences(PREFS_FILTER, MODE_PRIVATE);

        float minRating = prefs.getFloat(KEY_MIN_RATING, 0f);
        int   minYear   = prefs.getInt(KEY_MIN_YEAR, 1950);

        seekRating.setProgress((int)(minRating * 10));
        seekYear.setProgress(minYear - 1950);
        tvRatingValue.setText(String.format("⭐ Note min : %.1f", minRating));
        tvYearValue.setText("📅 Année min : " + minYear);
        cbHideAdult.setChecked(prefs.getBoolean(KEY_HIDE_ADULT, true));
        setSort(prefs.getString(KEY_SORT, "popularity"));

        cbAction.setChecked(prefs.getBoolean(KEY_GENRE_ACTION, false));
        cbComedy.setChecked(prefs.getBoolean(KEY_GENRE_COMEDY, false));
        cbDrama.setChecked(prefs.getBoolean(KEY_GENRE_DRAMA, false));
        cbHorror.setChecked(prefs.getBoolean(KEY_GENRE_HORROR, false));
        cbScifi.setChecked(prefs.getBoolean(KEY_GENRE_SCIFI, false));
        cbRomance.setChecked(prefs.getBoolean(KEY_GENRE_ROMANCE, false));
        cbAnimation.setChecked(prefs.getBoolean(KEY_GENRE_ANIM, false));
        cbThriller.setChecked(prefs.getBoolean(KEY_GENRE_THRILLER, false));
        cbDocu.setChecked(prefs.getBoolean(KEY_GENRE_DOCU, false));
        cbFantasy.setChecked(prefs.getBoolean(KEY_GENRE_FANTASY, false));
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.wrap(newBase));
    }

    // ── Méthode statique pour filtrer la liste dans MainActivity ─────────────
    public static java.util.List<MyMovieData> applyToList(
            Context ctx, java.util.List<MyMovieData> original) {

        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_FILTER, Context.MODE_PRIVATE);
        float minRating = prefs.getFloat(KEY_MIN_RATING, 0f);
        int   minYear   = prefs.getInt(KEY_MIN_YEAR, 1950);
        boolean hideAdult = prefs.getBoolean(KEY_HIDE_ADULT, true);
        String  sortBy    = prefs.getString(KEY_SORT, "popularity");

        java.util.List<MyMovieData> filtered = new java.util.ArrayList<>();
        for (MyMovieData m : original) {
            // Filtre note
            if (m.getMovieRating() < minRating) continue;
            // Filtre année
            String date = m.getMovieDate();
            if (date != null && date.length() >= 4) {
                try {
                    int year = Integer.parseInt(date.substring(0, 4));
                    if (year < minYear) continue;
                } catch (NumberFormatException ignored) {}
            }
            // Filtre +18 : si adult = true et hideAdult activé → exclure
            if (hideAdult && m.isAdult()) continue;
            // Filtre genres — si au moins un genre coché, le film doit en avoir un
            boolean anyGenreChecked =
                    prefs.getBoolean(KEY_GENRE_ACTION, false)  ||
                            prefs.getBoolean(KEY_GENRE_COMEDY, false)  ||
                            prefs.getBoolean(KEY_GENRE_DRAMA, false)   ||
                            prefs.getBoolean(KEY_GENRE_HORROR, false)  ||
                            prefs.getBoolean(KEY_GENRE_SCIFI, false)   ||
                            prefs.getBoolean(KEY_GENRE_ROMANCE, false) ||
                            prefs.getBoolean(KEY_GENRE_ANIM, false)    ||
                            prefs.getBoolean(KEY_GENRE_THRILLER, false)||
                            prefs.getBoolean(KEY_GENRE_DOCU, false)    ||
                            prefs.getBoolean(KEY_GENRE_FANTASY, false);

            if (anyGenreChecked) {
                boolean matchGenre =
                        (prefs.getBoolean(KEY_GENRE_ACTION,   false) && m.hasGenre(28))   ||
                                (prefs.getBoolean(KEY_GENRE_COMEDY,   false) && m.hasGenre(35))   ||
                                (prefs.getBoolean(KEY_GENRE_DRAMA,    false) && m.hasGenre(18))   ||
                                (prefs.getBoolean(KEY_GENRE_HORROR,   false) && m.hasGenre(27))   ||
                                (prefs.getBoolean(KEY_GENRE_SCIFI,    false) && m.hasGenre(878))  ||
                                (prefs.getBoolean(KEY_GENRE_ROMANCE,  false) && m.hasGenre(10749))||
                                (prefs.getBoolean(KEY_GENRE_ANIM,     false) && m.hasGenre(16))   ||
                                (prefs.getBoolean(KEY_GENRE_THRILLER, false) && m.hasGenre(53))   ||
                                (prefs.getBoolean(KEY_GENRE_DOCU,     false) && m.hasGenre(99))   ||
                                (prefs.getBoolean(KEY_GENRE_FANTASY,  false) && m.hasGenre(14));
                if (!matchGenre) continue;
            }
            filtered.add(m);
        }

        // Tri
        switch (sortBy) {
            case "rating":
                filtered.sort((a, b) -> Double.compare(b.getMovieRating(), a.getMovieRating()));
                break;
            case "year":
                filtered.sort((a, b) -> {
                    String da = a.getMovieDate() != null ? a.getMovieDate() : "";
                    String db = b.getMovieDate() != null ? b.getMovieDate() : "";
                    return db.compareTo(da); // plus récent en premier
                });
                break;
            case "title":
                filtered.sort((a, b) -> a.getMovieName().compareToIgnoreCase(b.getMovieName()));
                break;
            default: // popularity → ordre original
                break;
        }
        return filtered;
    }
}

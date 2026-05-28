package com.example.moviesapp_elkamili;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import android.widget.TextView;

public class MainActivity extends BaseActivity {
    private static final String TMDB_API_KEY = "80fa522bf899c23f656e712c4a62ea0b";
    private static final String BASE_URL     = "https://api.themoviedb.org/3/movie/popular";
    private static final String SEARCH_URL   = "https://api.themoviedb.org/3/search/movie";
    private static final String TAG          = "MainActivity";
    private static final int    TOTAL_PAGES  = 5;
    private static final int    SPEECH_REQUEST_CODE = 100;

    private RecyclerView     recyclerView;
    private MyMovieAdapter   myMovieAdapter;
    private EditText         searchEditText;
    private RequestQueue     requestQueue;

    private final List<MyMovieData> allMovies = new ArrayList<>();
    private boolean isSearching = false;

    private SensorManager sensorManager;
    private Sensor        accelerometer;
    private long          lastShakeTime = 0;

    // 🆕 Launcher pour FilterActivity
    private ActivityResultLauncher<Intent> filterLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 🆕 filterLauncher AVANT super.onCreate
        filterLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        applyCurrentFilters();
                    }
                });

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupBottomNav("home");

        getWindow().setNavigationBarColor(
                getResources().getColor(R.color.background_surface, getTheme()));

        searchEditText = findViewById(R.id.editTextSearch);
        ImageButton btnVoiceSearch = findViewById(R.id.btnVoiceSearch);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(false);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        requestQueue = Volley.newRequestQueue(this);

        // Boutons header existants
        btnVoiceSearch.setOnClickListener(v -> startVoiceRecognition());
        findViewById(R.id.btnChatHeader).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ChatActivity.class)));

        // 🆕 Bouton filtre
        findViewById(R.id.btnFilter).setOnClickListener(v ->
                filterLauncher.launch(new Intent(MainActivity.this, FilterActivity.class)));

        // 🆕 Bouton capteurs
        findViewById(R.id.btnSensors).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SensorsActivity.class)));

        // Charger 5 pages
        for (int page = 1; page <= TOTAL_PAGES; page++) {
            loadPopularMovies(page);
        }

        // Recherche
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    isSearching = false;
                    if (myMovieAdapter != null)
                        myMovieAdapter.getFilter().filter("");
                } else if (query.length() >= 3) {
                    isSearching = true;
                    searchMoviesOnTMDB(query);
                } else {
                    if (myMovieAdapter != null)
                        myMovieAdapter.getFilter().filter(query);
                }
            }
        });

        // Capteur secousse
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null)
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        // Tabs
        TextView tabPopular    = findViewById(R.id.tabPopular);
        TextView tabTopRated   = findViewById(R.id.tabTopRated);
        TextView tabUpcoming   = findViewById(R.id.tabUpcoming);
        TextView tabNowPlaying = findViewById(R.id.tabNowPlaying);

        tabPopular.setOnClickListener(v -> {
            setActiveTab(tabPopular, tabTopRated, tabUpcoming, tabNowPlaying);
            loadCategory("popular");
        });
        tabTopRated.setOnClickListener(v -> {
            setActiveTab(tabTopRated, tabPopular, tabUpcoming, tabNowPlaying);
            loadCategory("top_rated");
        });
        tabUpcoming.setOnClickListener(v -> {
            setActiveTab(tabUpcoming, tabPopular, tabTopRated, tabNowPlaying);
            loadCategory("upcoming");
        });
        tabNowPlaying.setOnClickListener(v -> {
            setActiveTab(tabNowPlaying, tabPopular, tabTopRated, tabUpcoming);
            loadCategory("now_playing");
        });

        // Shake manuel
        findViewById(R.id.btnShake).setOnClickListener(v -> showRandomMovie());

        // Greeting
        TextView greetingText = findViewById(R.id.greetingText);
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour < 12)       greeting = getString(R.string.greeting_morning);
        else if (hour < 18)  greeting = getString(R.string.greeting_afternoon);
        else                 greeting = getString(R.string.greeting_evening);
        greetingText.setText(greeting);
    }

    // ── Chargement films ────────────────────────────────────────────────────
    private void loadPopularMovies(int page) {
        String lang = LanguageManager.getTmdbLanguage(this);
        String url  = BASE_URL + "?api_key=" + TMDB_API_KEY
                + "&language=" + lang + "&page=" + page;

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray results = response.getJSONArray("results");
                        for (int i = 0; i < results.length(); i++) {
                            JSONObject obj = results.getJSONObject(i);

                            // 🆕 Parser adult + genre_ids + popularity
                            boolean adult      = obj.optBoolean("adult", false);
                            double  popularity = obj.optDouble("popularity", 0);
                            int     voteCount  = obj.optInt("vote_count", 0);
                            List<Integer> genreIds = new ArrayList<>();
                            JSONArray genres = obj.optJSONArray("genre_ids");
                            if (genres != null) {
                                for (int j = 0; j < genres.length(); j++)
                                    genreIds.add(genres.optInt(j));
                            }

                            allMovies.add(new MyMovieData(
                                    obj.getInt("id"),
                                    obj.optString("title", "No title"),
                                    obj.optString("release_date", ""),
                                    obj.optString("poster_path", ""),
                                    obj.optString("overview", ""),
                                    obj.optDouble("vote_average", 0),
                                    adult, genreIds, popularity, voteCount
                            ));
                        }
                        runOnUiThread(this::updateAdapter);
                    } catch (JSONException e) {
                        Log.e(TAG, "Erreur parsing page " + page, e);
                    }
                },
                error -> Log.e(TAG, "Erreur page " + page + ": " + error.getMessage()));
        requestQueue.add(req);
    }

    private void searchMoviesOnTMDB(String query) {
        String lang = LanguageManager.getTmdbLanguage(this);
        String url  = SEARCH_URL + "?api_key=" + TMDB_API_KEY
                + "&language=" + lang + "&query=" + query + "&page=1";

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray results = response.getJSONArray("results");
                        List<MyMovieData> searchResults = new ArrayList<>();
                        for (int i = 0; i < results.length(); i++) {
                            JSONObject obj = results.getJSONObject(i);

                            boolean adult      = obj.optBoolean("adult", false);
                            double  popularity = obj.optDouble("popularity", 0);
                            int     voteCount  = obj.optInt("vote_count", 0);
                            List<Integer> genreIds = new ArrayList<>();
                            JSONArray genres = obj.optJSONArray("genre_ids");
                            if (genres != null) {
                                for (int j = 0; j < genres.length(); j++)
                                    genreIds.add(genres.optInt(j));
                            }

                            searchResults.add(new MyMovieData(
                                    obj.getInt("id"),
                                    obj.optString("title", "No title"),
                                    obj.optString("release_date", ""),
                                    obj.optString("poster_path", ""),
                                    obj.optString("overview", ""),
                                    obj.optDouble("vote_average", 0),
                                    adult, genreIds, popularity, voteCount
                            ));
                        }
                        runOnUiThread(() -> {
                            if (myMovieAdapter != null)
                                myMovieAdapter.updateData(searchResults);
                        });
                    } catch (JSONException e) {
                        Log.e(TAG, "Erreur recherche", e);
                    }
                },
                error -> Log.e(TAG, "Erreur recherche: " + error.getMessage()));
        requestQueue.add(req);
    }

    private void loadCategory(String category) {
        allMovies.clear();
        if (myMovieAdapter != null) myMovieAdapter.updateData(new ArrayList<>());

        String lang = LanguageManager.getTmdbLanguage(this);
        String url  = "https://api.themoviedb.org/3/movie/" + category
                + "?api_key=" + TMDB_API_KEY + "&language=" + lang + "&page=1";

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray results = response.getJSONArray("results");
                        for (int i = 0; i < results.length(); i++) {
                            JSONObject obj = results.getJSONObject(i);

                            boolean adult      = obj.optBoolean("adult", false);
                            double  popularity = obj.optDouble("popularity", 0);
                            int     voteCount  = obj.optInt("vote_count", 0);
                            List<Integer> genreIds = new ArrayList<>();
                            JSONArray genres = obj.optJSONArray("genre_ids");
                            if (genres != null) {
                                for (int j = 0; j < genres.length(); j++)
                                    genreIds.add(genres.optInt(j));
                            }

                            allMovies.add(new MyMovieData(
                                    obj.getInt("id"),
                                    obj.optString("title", "No title"),
                                    obj.optString("release_date", ""),
                                    obj.optString("poster_path", ""),
                                    obj.optString("overview", ""),
                                    obj.optDouble("vote_average", 0),
                                    adult, genreIds, popularity, voteCount
                            ));
                        }
                        runOnUiThread(this::updateAdapter);
                    } catch (JSONException e) {
                        Log.e(TAG, "Erreur catégorie", e);
                    }
                },
                error -> Log.e(TAG, "Erreur catégorie: " + error.getMessage()));
        requestQueue.add(req);
    }

    // ── Adapter + Filtres ────────────────────────────────────────────────────
    private void updateAdapter() {
        // 🆕 Appliquer les filtres à chaque chargement
        List<MyMovieData> filtered = FilterActivity.applyToList(this, allMovies);
        if (myMovieAdapter == null) {
            myMovieAdapter = new MyMovieAdapter(filtered, this);
            recyclerView.setAdapter(myMovieAdapter);
        } else if (!isSearching) {
            myMovieAdapter.updateData(filtered);
        }
    }

    // 🆕 Appelé après retour de FilterActivity
    private void applyCurrentFilters() {
        if (myMovieAdapter == null) return;
        List<MyMovieData> filtered = FilterActivity.applyToList(this, allMovies);
        myMovieAdapter.updateData(filtered);
        int hidden = allMovies.size() - filtered.size();
        if (hidden > 0) {
            Toast.makeText(this,
                    "🔍 " + filtered.size() + " films · " + hidden + " masqués",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "✅ Filtres appliqués", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Recherche vocale ────────────────────────────────────────────────────
    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_prompt));
        try { startActivityForResult(intent, SPEECH_REQUEST_CODE); }
        catch (Exception e) {
            Toast.makeText(this, getString(R.string.voice_unavailable), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SPEECH_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty())
                searchEditText.setText(results.get(0));
        }
    }

    // ── Capteur secousse ────────────────────────────────────────────────────
    private final SensorEventListener shakeListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            float x = event.values[0], y = event.values[1], z = event.values[2];
            double acc = Math.sqrt(x*x + y*y + z*z);
            if (acc > 15) {
                long now = System.currentTimeMillis();
                if (now - lastShakeTime > 800) {
                    lastShakeTime = now;
                    showRandomMovie();
                }
            }
        }
        @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
    };

    private void showRandomMovie() {
        if (allMovies.isEmpty()) return;
        MyMovieData movie = allMovies.get(new Random().nextInt(allMovies.size()));
        Intent intent = new Intent(this, MovieDetailActivity.class);
        intent.putExtra("movieId", movie.getMovieId());
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        Toast.makeText(this, getString(R.string.surprise_movie), Toast.LENGTH_SHORT).show();
    }

    @Override protected void onResume() {
        super.onResume();
        if (sensorManager != null && accelerometer != null)
            sensorManager.registerListener(shakeListener, accelerometer,
                    SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override protected void onPause() {
        super.onPause();
        if (sensorManager != null) sensorManager.unregisterListener(shakeListener);
    }

    // ── Tabs UI ─────────────────────────────────────────────────────────────
    private void setActiveTab(TextView active, TextView... others) {
        active.setBackgroundResource(R.drawable.tab_active_bg);
        active.setTextColor(0xFFFFFFFF);
        active.setTypeface(null, android.graphics.Typeface.BOLD);
        for (TextView t : others) {
            t.setBackgroundResource(R.drawable.tab_inactive_bg);
            t.setTextColor(getResources().getColor(R.color.text_secondary, getTheme()));
            t.setTypeface(null, android.graphics.Typeface.NORMAL);
        }
    }
}
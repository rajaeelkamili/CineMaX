package com.example.moviesapp_elkamili;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import com.google.android.material.button.MaterialButton;

public class MovieDetailActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG                       = "MovieDetailActivity";
    private static final int    LOCATION_PERMISSION_CODE = 1001;
    private static final String TMDB_API_KEY             = "80fa522bf899c23f656e712c4a62ea0b";
    private static final LatLng CINEMA_LOCATION          = new LatLng(33.5896, -7.6035);

    private TextView  descriptionTextView, nameTextView;
    private ImageView img;
    private Button    playButton;
    private MaterialButton btnFavorite, btnChat;
    private String    trailerKey;
    private String    posterUrl;
    private RequestQueue           requestQueue;
    private GoogleMap              mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private int movieId;
    private double currentRating = 0;
    private TextView badgeRating, badgeYear, badgeDuration, badgeGenre;
    private RecyclerView castRecyclerView;
    private RecyclerView similarRecyclerView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        descriptionTextView = findViewById(R.id.Details);
        img = findViewById(R.id.imageview);
        nameTextView = findViewById(R.id.textName);
        badgeRating = findViewById(R.id.badgeRating);
        badgeYear = findViewById(R.id.badgeYear);
        badgeDuration = findViewById(R.id.badgeDuration);
        badgeGenre = findViewById(R.id.badgeGenre);
        playButton = findViewById(R.id.playButton);
        btnFavorite = (com.google.android.material.button.MaterialButton) findViewById(R.id.btnFavorite);
        btnChat     = (com.google.android.material.button.MaterialButton) findViewById(R.id.btnChat);

        castRecyclerView = findViewById(R.id.castRecyclerView);
        LinearLayoutManager layoutManager = new LinearLayoutManager(
                this, LinearLayoutManager.HORIZONTAL, false);
        castRecyclerView.setLayoutManager(layoutManager);

        similarRecyclerView = findViewById(R.id.similarRecyclerView);
        similarRecyclerView.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        requestQueue = Volley.newRequestQueue(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        movieId = getIntent().getIntExtra("movieId", -1);
        if (movieId != -1) {
            fetchMovieDetails(movieId);
        } else {
            descriptionTextView.setText("Unable to load movie.");
            Toast.makeText(this, "Invalid movie ID", Toast.LENGTH_SHORT).show();
        }

        playButton.setOnClickListener(v -> playTrailer());

        // Vérifier si déjà favori
        boolean alreadyFav = FavoritesManager.isFavorite(this, movieId);
        btnFavorite.setIconResource(alreadyFav
                ? android.R.drawable.btn_star_big_on
                : android.R.drawable.btn_star_big_off);
        btnFavorite.setIconTint(android.content.res.ColorStateList.valueOf(
                alreadyFav ? 0xFFE50914 : 0xFFFFFFFF));

        btnFavorite.setOnClickListener(v -> {
            if (FavoritesManager.isFavorite(this, movieId)) {
                FavoritesManager.removeFavorite(this, movieId);
                btnFavorite.setIconResource(android.R.drawable.btn_star_big_off);
                btnFavorite.setIconTint(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
                Toast.makeText(this, getString(R.string.removed_favorite), Toast.LENGTH_SHORT).show();
            } else {
                // Créer un objet MyMovieData minimal pour sauvegarder
                String title = nameTextView.getText().toString();
                String desc = descriptionTextView.getText().toString();
                MyMovieData movie = new MyMovieData(
                        movieId,
                        nameTextView.getText().toString(),
                        "",  // date non critique ici
                        posterUrl != null ? posterUrl.replace("https://image.tmdb.org/t/p/w780", "") : "",
                        descriptionTextView.getText().toString(),
                        currentRating  // ✅ rating réel au lieu de 0
                );
                FavoritesManager.addFavorite(this, movie);
                String userId = AppwriteService.getUserEmail(this);
                AppwriteService.addFavorite(
                        this,
                        "69fe6c77000a75fa4bef",
                        "favorites",
                        movieId,
                        nameTextView.getText().toString(),
                        posterUrl != null ? posterUrl : "",
                        userId,
                        new AppwriteService.FavoriteCallback() {
                            @Override public void onSuccess() {
                                Log.d("FAV", "Saved to Appwrite");
                            }
                            @Override public void onError(String error) {
                                Log.e("FAV", "Appwrite error: " + error);
                            }
                        }
                );
                btnFavorite.setIconResource(android.R.drawable.btn_star_big_on);
                btnFavorite.setIconTint(android.content.res.ColorStateList.valueOf(0xFFE50914));
                Toast.makeText(this, getString(R.string.added_favorite), Toast.LENGTH_SHORT).show();
            }
        });

        btnChat.setOnClickListener(v ->
                startActivity(new Intent(MovieDetailActivity.this, ChatActivity.class)));
        // Bouton caméra (selfie au cinéma)
        Button btnCamera = findViewById(R.id.btnCamera);
        if (btnCamera != null) {
            btnCamera.setOnClickListener(v -> {
                Intent intent = new Intent(this, CameraActivity.class);
                intent.putExtra("movieTitle", nameTextView.getText().toString());
                startActivity(intent);
            });
        }

// Bouton NFC
        Button btnNfc = findViewById(R.id.btnNfc);
        if (btnNfc != null) {
            btnNfc.setOnClickListener(v -> {
                Intent intent = new Intent(this, NFCActivity.class);
                intent.putExtra("movieId", movieId);
                intent.putExtra("movieTitle", nameTextView.getText().toString());
                startActivity(intent);
            });
        }

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        // Bouton retour avec transition
        getOnBackPressedDispatcher().addCallback(this,
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override public void handleOnBackPressed() {
                        finish();
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    }
                });
    }

    private void fetchMovieDetails(int id) {
        String lang       = LanguageManager.getTmdbLanguage(this);
        String detailsUrl = "https://api.themoviedb.org/3/movie/" + id
                + "?api_key=" + TMDB_API_KEY + "&language=" + lang;
        String videosUrl  = "https://api.themoviedb.org/3/movie/" + id
                + "/videos?api_key=" + TMDB_API_KEY + "&language=" + lang;

        JsonObjectRequest detailsReq = new JsonObjectRequest(Request.Method.GET, detailsUrl, null,
                response -> {
                        nameTextView.setText(response.optString("title", "Titre inconnu"));
                        String overview = response.optString("overview", "");
                        currentRating = response.optDouble("vote_average", 0);
                    // Badges enrichis
                    if (badgeRating != null)
                        badgeRating.setText(String.format("⭐ %.1f", currentRating));

                    String releaseDate = response.optString("release_date", "");
                    if (badgeYear != null && releaseDate.length() >= 4)
                        badgeYear.setText("📅 " + releaseDate.substring(0, 4));

                    int runtime = response.optInt("runtime", 0);
                    if (badgeDuration != null)
                        badgeDuration.setText(runtime > 0 ? "⏱ " + runtime + " min" : "⏱ --");

// Premier genre
                    org.json.JSONArray genres = response.optJSONArray("genres");
                    if (badgeGenre != null && genres != null && genres.length() > 0) {
                        try {
                            String genre = genres.getJSONObject(0).optString("name", "");
                            badgeGenre.setText("🎬 " + genre);
                        } catch (org.json.JSONException ignored) {}
                    }
                        descriptionTextView.setText(overview.isEmpty() ? "Aucune description disponible." : overview);
                        String poster = response.optString("poster_path", "");
                        if (!poster.isEmpty()) {
                            posterUrl = "https://image.tmdb.org/t/p/w780" + poster;
                            Glide.with(this).load(posterUrl)
                                    .placeholder(android.R.drawable.ic_menu_gallery)
                                    .centerCrop().into(img);
                            // Ajouter à l'historique automatiquement à l'ouverture
                            MyMovieData watched = new MyMovieData(
                                    id,
                                    response.optString("title",""),
                                    response.optString("release_date",""),
                                    response.optString("poster_path",""),
                                    response.optString("overview",""),
                                    response.optDouble("vote_average", 0));
                            FavoritesManager.addToHistory(MovieDetailActivity.this, watched);
                        }
                    },
                error -> {
                    Log.e(TAG, "Erreur détails : " + error.getMessage());
                    descriptionTextView.setText("Loading failed.");
                    Toast.makeText(this, "Error loading movie", Toast.LENGTH_SHORT).show();
                });

        JsonObjectRequest videosReq = new JsonObjectRequest(Request.Method.GET, videosUrl, null,
                response -> {
                    try {
                        JSONArray results = response.optJSONArray("results");
                        if (results != null) {
                            for (int i = 0; i < results.length(); i++) {
                                JSONObject v = results.getJSONObject(i);
                                if ("Trailer".equals(v.optString("type"))
                                        && "YouTube".equals(v.optString("site"))) {
                                    trailerKey = v.getString("key");
                                    break;
                                }
                            }
                        }
                        if (trailerKey == null) {
                            playButton.setText(getString(R.string.no_trailer));
                            playButton.setEnabled(false);
                        }
                    } catch (JSONException e) { Log.e(TAG, e.getMessage()); }
                },
                error -> Log.e(TAG, "Erreur vidéos : " + error.getMessage()));

        requestQueue.add(detailsReq);
        requestQueue.add(videosReq);
        // Requête casting
        String creditsUrl = "https://api.themoviedb.org/3/movie/" + id
                + "/credits?api_key=" + TMDB_API_KEY;

        JsonObjectRequest creditsReq = new JsonObjectRequest(Request.Method.GET, creditsUrl, null,
                response -> {
                    JSONArray castArray = response.optJSONArray("cast");
                    if (castArray == null) return;

                    List<CastAdapter.CastMember> castList = new ArrayList<>();
                    // On prend les 10 premiers acteurs max
                    int limit = Math.min(castArray.length(), 10);
                    for (int i = 0; i < limit; i++) {
                        try {
                            JSONObject actor = castArray.getJSONObject(i);
                            String name        = actor.optString("name", "");
                            String character   = actor.optString("character", "");
                            String profilePath = actor.optString("profile_path", "");
                            castList.add(new CastAdapter.CastMember(name, character, profilePath));
                        } catch (JSONException e) {
                            Log.e(TAG, "Erreur cast : " + e.getMessage());
                        }
                    }
                    CastAdapter castAdapter = new CastAdapter(castList, MovieDetailActivity.this);
                    castRecyclerView.setAdapter(castAdapter);
                },
                error -> Log.e(TAG, "Erreur credits : " + error.getMessage()));

        requestQueue.add(creditsReq);
        // Requête films similaires
        String similarUrl = "https://api.themoviedb.org/3/movie/" + id
                + "/similar?api_key=" + TMDB_API_KEY + "&language=en-US&page=1";

        JsonObjectRequest similarReq = new JsonObjectRequest(Request.Method.GET, similarUrl, null,
                response -> {
                    JSONArray results = response.optJSONArray("results");
                    if (results == null) return;

                    List<MyMovieData> similarList = new ArrayList<>();
                    int limit = Math.min(results.length(), 10);
                    for (int i = 0; i < limit; i++) {
                        try {
                            JSONObject obj = results.getJSONObject(i);
                            // On ignore les films sans poster
                            String poster = obj.optString("poster_path", "");
                            if (poster.isEmpty()) continue;

                            similarList.add(new MyMovieData(
                                    obj.optInt("id", 0),
                                    obj.optString("title", ""),
                                    obj.optString("release_date", ""),
                                    poster,
                                    obj.optString("overview", ""),
                                    obj.optDouble("vote_average", 0)
                            ));
                        } catch (JSONException e) {
                            Log.e(TAG, "Erreur similar : " + e.getMessage());
                        }
                    }

                    SimilarMoviesAdapter adapter =
                            new SimilarMoviesAdapter(similarList, MovieDetailActivity.this);
                    similarRecyclerView.setAdapter(adapter);
                },
                error -> Log.e(TAG, "Erreur similar : " + error.getMessage()));

        requestQueue.add(similarReq);
    }

    private void playTrailer() {
        if (trailerKey == null || trailerKey.isEmpty()) {
            Toast.makeText(this, "Trailer not available", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent appIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:" + trailerKey));
        Intent webIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/watch?v=" + trailerKey));
        try { startActivity(appIntent); }
        catch (android.content.ActivityNotFoundException e) { startActivity(webIntent); }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.addMarker(new MarkerOptions()
                .position(CINEMA_LOCATION).title("Cinéma").snippet("Cinéma le plus proche"));
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            moveToCurrentLocation();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_CODE);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(CINEMA_LOCATION, 14));
        }
    }

    private void moveToCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null)
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                                new LatLng(location.getLatitude(), location.getLongitude()), 15));
                    else {
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(CINEMA_LOCATION, 14));
                        Toast.makeText(this, getString(R.string.activate_gps), Toast.LENGTH_SHORT).show();

                    }
                })
                .addOnFailureListener(e ->
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(CINEMA_LOCATION, 14)));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_CODE && mMap != null
                && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED)
                mMap.setMyLocationEnabled(true);
            moveToCurrentLocation();
        }
    }
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.wrap(newBase));
    }
}

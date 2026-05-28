package com.example.moviesapp_elkamili;

import java.util.List;
import java.util.ArrayList;

/**
 * MyMovieData — Modèle de données enrichi
 * Ajouts par rapport à la version originale :
 *  - adult (boolean) → filtre +18
 *  - genreIds (List<Integer>) → filtrage par genre
 *  - popularity (double) → tri par popularité
 *  - voteCount (int) → fiabilité de la note
 */
public class MyMovieData {
    private int           movieId;
    private String        movieName;
    private String        movieDate;
    private String        movieImage;
    private String        movieDescription;
    private double        movieRating;

    // ── Nouveaux champs ──────────────────────
    private boolean       adult;
    private List<Integer> genreIds;
    private double        popularity;
    private int           voteCount;

    // ── Constructeur original (compatibilité) ─
    public MyMovieData(int movieId, String movieName, String movieDate,
                       String movieImage, String movieDescription, double movieRating) {
        this.movieId          = movieId;
        this.movieName        = movieName;
        this.movieDate        = movieDate;
        this.movieImage       = movieImage;
        this.movieDescription = movieDescription;
        this.movieRating      = movieRating;
        this.adult            = false;
        this.genreIds         = new ArrayList<>();
        this.popularity       = 0;
        this.voteCount        = 0;
    }

    // ── Constructeur complet ──────────────────
    public MyMovieData(int movieId, String movieName, String movieDate,
                       String movieImage, String movieDescription, double movieRating,
                       boolean adult, List<Integer> genreIds, double popularity, int voteCount) {
        this(movieId, movieName, movieDate, movieImage, movieDescription, movieRating);
        this.adult      = adult;
        this.genreIds   = genreIds != null ? genreIds : new ArrayList<>();
        this.popularity = popularity;
        this.voteCount  = voteCount;
    }

    // ── Getters originaux ─────────────────────
    public int    getMovieId()          { return movieId; }
    public String getMovieName()        { return movieName; }
    public String getMovieDate()        { return movieDate; }
    public String getMovieImage()       { return movieImage; }
    public String getMovieDescription() { return movieDescription; }
    public double getMovieRating()      { return movieRating; }

    // ── Nouveaux getters ──────────────────────
    public boolean       isAdult()      { return adult; }
    public List<Integer> getGenreIds()  { return genreIds; }
    public double        getPopularity(){ return popularity; }
    public int           getVoteCount() { return voteCount; }

    // ── Setters (utiles pour modification) ────
    public void setAdult(boolean adult)             { this.adult = adult; }
    public void setGenreIds(List<Integer> genreIds) { this.genreIds = genreIds; }
    public void setPopularity(double popularity)    { this.popularity = popularity; }
    public void setVoteCount(int voteCount)         { this.voteCount = voteCount; }

    /**
     * Vérifie si le film appartient à un genre donné (par TMDB genre ID)
     * IDs courants : 28=Action, 35=Comédie, 18=Drame, 27=Horreur,
     *                878=SF, 10749=Romance, 16=Animation, 53=Thriller,
     *                99=Documentaire, 14=Fantaisie
     */
    public boolean hasGenre(int genreId) {
        if (genreIds == null) return false;
        return genreIds.contains(genreId);
    }
}

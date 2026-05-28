package com.example.moviesapp_elkamili;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class SimilarMoviesAdapter extends RecyclerView.Adapter<SimilarMoviesAdapter.ViewHolder> {

    private final List<MyMovieData> movies;
    private final Context           context;

    public SimilarMoviesAdapter(List<MyMovieData> movies, Context context) {
        this.movies  = movies;
        this.context = context;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_similar_movie, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MyMovieData movie = movies.get(position);

        holder.movieName.setText(movie.getMovieName());
        holder.movieRating.setText(String.format("⭐ %.1f", movie.getMovieRating()));

        // Couleur du rating
        double r = movie.getMovieRating();
        holder.movieRating.setTextColor(r >= 7.5 ? 0xFF4CAF50 : r >= 6.0 ? 0xFFFFD700 : 0xFFFF5722);

        Glide.with(context)
                .load("https://image.tmdb.org/t/p/w342" + movie.getMovieImage())
                .placeholder(R.drawable.image_placeholder_bg)
                .centerCrop()
                .into(holder.movieImage);

        // Animation entrée
        holder.itemView.setAlpha(0f);
        holder.itemView.animate()
                .alpha(1f)
                .setDuration(300)
                .setStartDelay(position * 60L)
                .start();

        // Clic → ouvre le détail du film similaire
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MovieDetailActivity.class);
            intent.putExtra("movieId", movie.getMovieId());
            // Animation de transition
            if (context instanceof android.app.Activity) {
                context.startActivity(intent);
                ((android.app.Activity) context).overridePendingTransition(
                        android.R.anim.fade_in, android.R.anim.fade_out);
            } else {
                context.startActivity(intent);
            }
        });
    }

    @Override public int getItemCount() { return movies.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView movieImage;
        TextView  movieName, movieRating;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            movieImage   = itemView.findViewById(R.id.similarMovieImage);
            movieName    = itemView.findViewById(R.id.similarMovieName);
            movieRating  = itemView.findViewById(R.id.similarMovieRating);
        }
    }
}
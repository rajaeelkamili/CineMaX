package com.example.moviesapp_elkamili;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class MyMovieAdapter extends RecyclerView.Adapter<MyMovieAdapter.ViewHolder>
        implements Filterable {

    private List<MyMovieData> originalMovieData;
    private List<MyMovieData> filteredMovieData;
    private final Context context;

    public MyMovieAdapter(List<MyMovieData> data, Context context) {
        this.originalMovieData = new ArrayList<>(data);
        this.filteredMovieData = new ArrayList<>(data);
        this.context           = context;
    }

    public void updateData(List<MyMovieData> newData) {
        originalMovieData = new ArrayList<>(newData);
        filteredMovieData = new ArrayList<>(newData);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_movie_item_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MyMovieData movie = filteredMovieData.get(position);

        holder.textViewName.setText(movie.getMovieName());

        String date = movie.getMovieDate();
        holder.textViewDate.setText(date.length() >= 4 ? date.substring(0, 4) : date);

        if (holder.textViewRating != null) {
            double rating = movie.getMovieRating();
            holder.textViewRating.setText(String.format("⭐ %.1f", rating));
            if (rating >= 7.5)
                holder.textViewRating.setTextColor(0xFF4CAF50);
            else if (rating >= 6.0)
                holder.textViewRating.setTextColor(0xFFFFD700);
            else
                holder.textViewRating.setTextColor(0xFFFF5722);
        }

        Glide.with(context)
                .load("https://image.tmdb.org/t/p/w342" + movie.getMovieImage())
                .placeholder(R.drawable.image_placeholder_bg)
                .into(holder.movieImage);

        // Animation entrée
        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationY(30f);
        holder.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(300)
                .setStartDelay(Math.min(position * 60L, 400L))
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();

        // ✅ FIX SCROLL : séparer animation press et click proprement
        holder.itemView.setOnTouchListener(new View.OnTouchListener() {
            private boolean moved = false;
            private float startX, startY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        moved = false;
                        startX = event.getX();
                        startY = event.getY();
                        v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(100).start();
                        break;
                    case MotionEvent.ACTION_MOVE:
                        // Si déplacement > 10px → c'est un scroll, pas un click
                        if (Math.abs(event.getX() - startX) > 10
                                || Math.abs(event.getY() - startY) > 10) {
                            moved = true;
                            v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                        v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        if (!moved) {
                            // Vrai click seulement si pas de scroll
                            Intent intent = new Intent(context, MovieDetailActivity.class);
                            intent.putExtra("movieId", movie.getMovieId());
                            context.startActivity(intent);
                        }
                        break;
                    case MotionEvent.ACTION_CANCEL:
                        moved = true;
                        v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        break;
                }
                return true; // ✅ true = on gère tout nous-mêmes
            }
        });

        // Supprimer l'ancien onClickListener (géré dans onTouch)
        holder.itemView.setOnClickListener(null);
    }

    @Override public int getItemCount() { return filteredMovieData.size(); }

    public int getMovieIdAt(int position) {
        return (position >= 0 && position < filteredMovieData.size())
                ? filteredMovieData.get(position).getMovieId() : -1;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView movieImage;
        TextView  textViewName, textViewDate, textViewRating;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            movieImage     = itemView.findViewById(R.id.imageview);
            textViewName   = itemView.findViewById(R.id.textName);
            textViewDate   = itemView.findViewById(R.id.textdate);
            textViewRating = itemView.findViewById(R.id.textRating);
        }
    }

    @Override public Filter getFilter() { return movieFilter; }

    private final Filter movieFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<MyMovieData> list = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                list.addAll(originalMovieData);
            } else {
                String pattern = constraint.toString().toLowerCase().trim();
                for (MyMovieData m : originalMovieData)
                    if (m.getMovieName().toLowerCase().contains(pattern))
                        list.add(m);
            }
            FilterResults r = new FilterResults();
            r.values = list;
            return r;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            filteredMovieData.clear();
            filteredMovieData.addAll((List<MyMovieData>) results.values);
            notifyDataSetChanged();
        }
    };
}
package com.example.moviesapp_elkamili;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;

import java.util.List;

public class CastAdapter extends RecyclerView.Adapter<CastAdapter.ViewHolder> {

    public static class CastMember {
        public final String name;
        public final String character;
        public final String profilePath; // ex: "/abc123.jpg"

        public CastMember(String name, String character, String profilePath) {
            this.name        = name;
            this.character   = character;
            this.profilePath = profilePath;
        }
    }

    private final List<CastMember> castList;
    private final Context          context;

    public CastAdapter(List<CastMember> castList, Context context) {
        this.castList = castList;
        this.context  = context;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cast, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CastMember member = castList.get(position);

        holder.actorName.setText(member.name);
        holder.actorCharacter.setText(member.character);

        // Animation entrée décalée
        holder.itemView.setAlpha(0f);
        holder.itemView.animate()
                .alpha(1f)
                .setDuration(300)
                .setStartDelay(position * 50L)
                .start();

        if (member.profilePath != null && !member.profilePath.isEmpty()) {
            Glide.with(context)
                    .load("https://image.tmdb.org/t/p/w185" + member.profilePath)
                    .transform(new CircleCrop())
                    .placeholder(R.drawable.cast_circle_bg)
                    .into(holder.actorImage);
        } else {
            // Pas de photo → initiales sur fond coloré
            holder.actorImage.setImageResource(R.drawable.cast_circle_bg);
        }
    }

    @Override public int getItemCount() { return castList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView actorImage;
        TextView  actorName, actorCharacter;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            actorImage      = itemView.findViewById(R.id.actorImage);
            actorName       = itemView.findViewById(R.id.actorName);
            actorCharacter  = itemView.findViewById(R.id.actorCharacter);
        }
    }
}
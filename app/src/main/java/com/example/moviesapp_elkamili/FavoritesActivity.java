package com.example.moviesapp_elkamili;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FavoritesActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        String mode = getIntent().getStringExtra("mode");
        boolean isHistory = "history".equals(mode);

        setupBottomNav(isHistory ? "history" : "favorites");

        TextView tvTitle   = findViewById(R.id.tvFavTitle);
        RecyclerView rv    = findViewById(R.id.rvFavorites);
        TextView tvEmpty   = findViewById(R.id.tvEmpty);
        Button btnClear    = findViewById(R.id.btnClear);

        tvTitle.setText(isHistory ? getString(R.string.my_history) : getString(R.string.my_favorites));
        btnClear.setVisibility(isHistory ? View.VISIBLE : View.GONE);

        List<MyMovieData> list = isHistory
                ? FavoritesManager.getHistory(this)
                : FavoritesManager.getFavorites(this);

        if (list.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText(isHistory ? getString(R.string.empty_history) : getString(R.string.empty_favorites));
            rv.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rv.setVisibility(View.VISIBLE);
            rv.setLayoutManager(new LinearLayoutManager(this));
            rv.setAdapter(new MyMovieAdapter(list, this));
        }

        btnClear.setOnClickListener(v -> {
            FavoritesManager.clearHistory(this);
            list.clear();
            // null-check avant notifyDataSetChanged
            if (rv.getAdapter() != null) rv.getAdapter().notifyDataSetChanged();
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText(getString(R.string.history_cleared));
            rv.setVisibility(View.GONE);
        });
    }

}
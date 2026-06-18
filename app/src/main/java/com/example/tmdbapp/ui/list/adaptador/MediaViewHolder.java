package com.example.tmdbapp.ui.list.adaptador;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.tmdbapp.R;
import com.example.tmdbapp.model.MediaItem;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.Locale;

public class MediaViewHolder extends RecyclerView.ViewHolder {

    private final ShapeableImageView imgPoster;
    private final TextView txtTitulo;
    private final Chip chipYear;
    private final Chip chipRating;
    private final FloatingActionButton btnAdd;

    public MediaViewHolder(View itemView) {
        super(itemView);

        imgPoster = itemView.findViewById(R.id.imgPoster);
        txtTitulo = itemView.findViewById(R.id.txtTitulo);
        chipYear = itemView.findViewById(R.id.chipYear);
        chipRating = itemView.findViewById(R.id.chipRating);

        btnAdd = itemView.findViewById(R.id.btnAdd);
    }

    public void bind(MediaItem item, MediaAdaptador.OnClick onClick, MediaAdaptador.OnAdd onAdd) {

        txtTitulo.setText(item.getTituloVisible());

        String year = item.getYear();
        chipYear.setText(year != null ? year : "—");

        if (item.vote_average > 0) {
            chipRating.setText("⭐ " + String.format(Locale.US, "%.1f", item.vote_average));
        } else {
            chipRating.setText("⭐ —");
        }

        Glide.with(itemView.getContext())
                .load(item.getPosterUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .transition(DrawableTransitionOptions.withCrossFade(180))
                .into(imgPoster);

        itemView.setOnClickListener(v -> {
            if (onClick != null) onClick.onClick(item);
        });

        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> {
                if (onAdd != null) onAdd.onAdd(item);
            });
        }
    }
}

package com.example.tmdbapp.ui.list.adaptador;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.tmdbapp.R;
import com.example.tmdbapp.model.CastItem;
import com.google.android.material.imageview.ShapeableImageView;

public class CastViewHolder extends RecyclerView.ViewHolder {

    private final ShapeableImageView img;
    private final TextView txtName;
    private final TextView txtChar;

    public CastViewHolder(@NonNull View itemView) {
        super(itemView);
        img = itemView.findViewById(R.id.imgCast);
        txtName = itemView.findViewById(R.id.txtCastName);
        txtChar = itemView.findViewById(R.id.txtCastChar);
    }

    public void bind(CastItem c) {
        txtName.setText(c.name != null ? c.name : "—");
        txtChar.setText(c.character != null ? c.character : "");

        Glide.with(itemView.getContext())
                .load(c.getProfileUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .transition(DrawableTransitionOptions.withCrossFade(180))
                .into(img);
    }
}

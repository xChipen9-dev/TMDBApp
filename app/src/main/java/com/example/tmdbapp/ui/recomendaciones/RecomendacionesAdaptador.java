package com.example.tmdbapp.ui.recomendaciones;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tmdbapp.R;
import com.example.tmdbapp.model.MediaItem;

import java.util.ArrayList;
import java.util.List;

public class RecomendacionesAdaptador extends RecyclerView.Adapter<RecomendacionesAdaptador.RecVH> {

    public interface OnClick {
        void onOpen(MediaItem item);
    }

    private final List<MediaItem> data = new ArrayList<>();
    private final OnClick cb;

    public RecomendacionesAdaptador(OnClick cb) {
        this.cb = cb;
    }

    //Borra datos anteriores por nuevos
    public void submit(List<MediaItem> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recomendaciones, parent, false);
        return new RecVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecVH holder, int position) {
        MediaItem item = data.get(position);

        //Mostrar
        holder.txtTitulo.setText(item.getTituloVisible());
        holder.txtOverview.setText(
                item.overview != null && !item.overview.trim().isEmpty()
                        ? item.overview
                        : "Sin descripción disponible."
        );

        Glide.with(holder.itemView.getContext())
                .load(item.getPosterUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.imgPoster);

        holder.itemView.setOnClickListener(v -> cb.onOpen(item));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class RecVH extends RecyclerView.ViewHolder {
        ImageView imgPoster;
        TextView txtTitulo;
        TextView txtOverview;

        public RecVH(@NonNull View itemView) {
            super(itemView);
            imgPoster = itemView.findViewById(R.id.imgPosterRec);
            txtTitulo = itemView.findViewById(R.id.txtTituloRec);
            txtOverview = itemView.findViewById(R.id.txtOverviewRec);
        }
    }
}
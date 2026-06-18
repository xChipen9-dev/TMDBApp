package com.example.tmdbapp.ui.seguimiento;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tmdbapp.R;
import com.example.tmdbapp.data.remoto.TmdbConfig;
import com.example.tmdbapp.model.SeguimientoFirestore;

import java.util.ArrayList;
import java.util.List;

public class SeguimientoAdaptador extends RecyclerView.Adapter<SeguimientoViewHolder> {

    public interface OnClick {
        void onRemove(SeguimientoFirestore e);
        void onOpen(SeguimientoFirestore e);
        void onLongOpen(SeguimientoFirestore e);
        void onProgreso(SeguimientoFirestore e);
    }

    private final List<SeguimientoFirestore> data = new ArrayList<>();
    private final OnClick cb;

    public SeguimientoAdaptador(OnClick cb) {
        this.cb = cb;
    }

    public void submit(List<SeguimientoFirestore> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SeguimientoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_seguimiento, parent, false);
        return new SeguimientoViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SeguimientoViewHolder holder, int position) {
        SeguimientoFirestore e = data.get(position);

        holder.txtTitulo.setText(e.titulo != null ? e.titulo : "—");
        holder.txtSub.setText("Progreso: " + e.progreso + "%");

        String url = e.posterUrl;
        if (url != null && url.startsWith("/")) {
            url = TmdbConfig.IMAGE_BASE + url;
        }

        Glide.with(holder.itemView.getContext())
                .load(url)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.imgPoster);

        holder.btnRemove.setOnClickListener(v -> cb.onRemove(e));
        holder.btnProgreso.setOnClickListener(v -> cb.onProgreso(e));

        holder.itemView.setOnClickListener(v -> cb.onOpen(e));
        holder.itemView.setOnLongClickListener(v -> {
            cb.onLongOpen(e);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }
}
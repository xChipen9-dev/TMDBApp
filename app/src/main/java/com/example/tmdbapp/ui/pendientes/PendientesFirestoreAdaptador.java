package com.example.tmdbapp.ui.pendientes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tmdbapp.R;
import com.example.tmdbapp.data.remoto.TmdbConfig;
import com.example.tmdbapp.model.PendientesFirestore;

import java.util.ArrayList;
import java.util.List;

public class PendientesFirestoreAdaptador extends RecyclerView.Adapter<PendientesViewHolder> {

    public interface OnClick {
        void onOpen(PendientesFirestore e);
        void onRemove(PendientesFirestore e);
    }

    private final List<PendientesFirestore> data = new ArrayList<>();
    private final OnClick cb;

    public PendientesFirestoreAdaptador(OnClick cb) {
        this.cb = cb;
    }

    public void submit(List<PendientesFirestore> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PendientesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pendiente, parent, false);
        return new PendientesViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PendientesViewHolder holder, int position) {
        PendientesFirestore e = data.get(position);

        holder.txtTitulo.setText(e.titulo);

        String tipoES = "movie".equals(e.mediaType) ? "Película" : "Serie";
        holder.txtSub.setText(tipoES + " · " + (e.year != null ? e.year : "—"));

        String poster = e.posterUrl;
        if (poster != null && poster.startsWith("/")) {
            poster = TmdbConfig.IMAGE_BASE + poster;
        }

        Glide.with(holder.itemView.getContext())
                .load(poster)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.imgPoster);

        holder.itemView.setOnClickListener(v -> cb.onOpen(e));
        holder.btnRemove.setOnClickListener(v -> cb.onRemove(e));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }
}
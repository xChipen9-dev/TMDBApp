package com.example.tmdbapp.ui.list.adaptador;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.example.tmdbapp.R;
import com.example.tmdbapp.model.MediaItem;

import java.util.ArrayList;
import java.util.List;

public class MediaAdaptador extends RecyclerView.Adapter<MediaViewHolder> {

    public interface OnClick {
        void onClick(MediaItem item);
    }

    public interface OnAdd {
        void onAdd(MediaItem item);
    }

    private final List<MediaItem> data = new ArrayList<>();
    private final OnClick onClick;
    private final OnAdd onAdd;

    public MediaAdaptador(OnClick onClick, OnAdd onAdd) {
        this.onClick = onClick;
        this.onAdd = onAdd;
    }

    public void submit(List<MediaItem> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @Override
    public MediaViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_media, parent, false);
        return new MediaViewHolder(v);
    }

    @Override
    public void onBindViewHolder(MediaViewHolder holder, int position) {
        holder.bind(data.get(position), onClick, onAdd);
    }

    @Override
    public int getItemCount() {
        return data.size();
    }
}

package com.example.tmdbapp.ui.pendientes;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.tmdbapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;

public class PendientesViewHolder extends RecyclerView.ViewHolder {

    public final ShapeableImageView imgPoster;
    public final TextView txtTitulo;
    public final TextView txtSub;
    public final MaterialButton btnRemove;

    public PendientesViewHolder(View itemView) {
        super(itemView);
        imgPoster = itemView.findViewById(R.id.imgPendientePoster);
        txtTitulo = itemView.findViewById(R.id.txtPendienteTitulo);
        txtSub = itemView.findViewById(R.id.txtPendienteSub);
        btnRemove = itemView.findViewById(R.id.btnRemovePendiente);
    }
}

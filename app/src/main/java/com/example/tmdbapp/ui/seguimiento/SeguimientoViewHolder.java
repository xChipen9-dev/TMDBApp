package com.example.tmdbapp.ui.seguimiento;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tmdbapp.R;
import com.google.android.material.button.MaterialButton;

public class SeguimientoViewHolder extends RecyclerView.ViewHolder {

    ImageView imgPoster;
    TextView txtTitulo;
    TextView txtSub;
    MaterialButton btnProgreso;
    MaterialButton btnRemove;

    public SeguimientoViewHolder(@NonNull View itemView) {
        super(itemView);

        imgPoster = itemView.findViewById(R.id.imgPoster);
        txtTitulo = itemView.findViewById(R.id.txtTitulo);
        txtSub = itemView.findViewById(R.id.txtSub);
        btnProgreso = itemView.findViewById(R.id.btnProgreso);
        btnRemove = itemView.findViewById(R.id.btnRemove);
    }
}
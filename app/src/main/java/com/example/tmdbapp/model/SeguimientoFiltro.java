package com.example.tmdbapp.model;

import com.google.firebase.Timestamp;

public class SeguimientoFiltro {

    public String texto = "";
    public String orderBy = "updatedAt";
    public boolean ascending = false;

    public Timestamp fechaDesde = null;
    public Timestamp fechaHasta = null;

    public Double ratingMin = null;
    public Double ratingMax = null;

    public SeguimientoFiltro() {
    }
}
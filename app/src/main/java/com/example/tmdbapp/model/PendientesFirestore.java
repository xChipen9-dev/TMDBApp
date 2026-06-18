package com.example.tmdbapp.model;

public class PendientesFirestore {
    public int tmdbId;
    public String mediaType;
    public String titulo;
    public String posterUrl;
    public String year;

    public PendientesFirestore() {
    }

    public PendientesFirestore(int tmdbId, String mediaType, String titulo, String posterUrl, String year) {
        this.tmdbId = tmdbId;
        this.mediaType = mediaType;
        this.titulo = titulo;
        this.posterUrl = posterUrl;
        this.year = year;
    }
}
package com.example.tmdbapp.model;

import com.google.firebase.Timestamp;

public class SeguimientoFirestore {
    public String docId;
    public int tmdbId;
    public String mediaType;
    public String titulo;
    public String posterUrl;
    public int progreso;
    public Double rating;
    public Timestamp watchDate;
    public Timestamp updatedAt;
    public String comment;
    public String memoryImageUrl;

    public SeguimientoFirestore() {
    }
}
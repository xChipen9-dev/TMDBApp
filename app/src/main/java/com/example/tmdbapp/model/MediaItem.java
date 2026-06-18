package com.example.tmdbapp.model;

import com.example.tmdbapp.data.remoto.TmdbConfig;

public class MediaItem {
    public int id;

    public String title;
    public String name;

    public String overview;
    public String poster_path;

    public double vote_average;

    public String release_date;
    public String first_air_date;

    public String getTituloVisible() {
        return (title != null && !title.isEmpty()) ? title : name;
    }

    public String getPosterUrl() {
        return poster_path == null ? null : (TmdbConfig.IMAGE_BASE + poster_path);
    }

    public String getYear() {
        String date = null;

        if (release_date != null && !release_date.isEmpty()) date = release_date;
        if (date == null && first_air_date != null && !first_air_date.isEmpty()) date = first_air_date;

        if (date == null || date.length() < 4) return null;
        return date.substring(0, 4);
    }
}

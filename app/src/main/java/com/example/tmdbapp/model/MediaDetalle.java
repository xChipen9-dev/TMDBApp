package com.example.tmdbapp.model;

import com.example.tmdbapp.data.remoto.TmdbConfig;
import java.util.List;

public class MediaDetalle {

    public int id;

    public String title;
    public String name;

    public String overview;

    public String poster_path;
    public String backdrop_path;

    public double vote_average;
    public int vote_count;

    public double popularity;

    public String release_date;
    public String first_air_date;

    public int runtime;
    public int number_of_seasons;

    public String original_language;

    public List<Genero> genres;
    public String getTituloVisible() {
        return (title != null && !title.isEmpty()) ? title : name;
    }

    public String getPosterUrl() {
        return poster_path == null ? null : (TmdbConfig.IMAGE_BASE + poster_path);
    }

    public String getBackdropUrl() {
        return backdrop_path == null ? null : (TmdbConfig.IMAGE_BASE + backdrop_path);
    }

    public String getYear() {
        String date = null;
        if (release_date != null && release_date.length() >= 4) date = release_date;
        if (date == null && first_air_date != null && first_air_date.length() >= 4) date = first_air_date;
        return date == null ? null : date.substring(0, 4);
    }

    public String getLanguageUpper() {
        return original_language == null ? null : original_language.toUpperCase();
    }

    public String getGenresText() {
        if (genres == null || genres.isEmpty()) return null;

        StringBuilder sb = new StringBuilder();
        for (Genero g : genres) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append(g.name);
        }
        return sb.toString();
    }

    public static class Genero {
        public int id;
        public String name;
    }
}

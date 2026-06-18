package com.example.tmdbapp.model;

import com.example.tmdbapp.data.remoto.TmdbConfig;

public class CastItem {
    public int id;
    public String name;
    public String character;
    public String profile_path;

    public String getProfileUrl() {
        return profile_path == null ? null : (TmdbConfig.IMAGE_BASE + profile_path);
    }
}

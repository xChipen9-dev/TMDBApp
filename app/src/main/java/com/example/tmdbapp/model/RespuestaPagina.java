package com.example.tmdbapp.model;

import java.util.List;

public class RespuestaPagina<T> {
    public int page;
    public int total_pages;
    public List<T> results;
}

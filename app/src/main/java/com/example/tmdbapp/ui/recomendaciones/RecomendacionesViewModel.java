package com.example.tmdbapp.ui.recomendaciones;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.tmdbapp.data.repositorio.RecomendacionesRepositorio;
import com.example.tmdbapp.model.MediaItem;
import com.example.tmdbapp.util.recurso;

import java.util.List;

public class RecomendacionesViewModel extends ViewModel {

    private final RecomendacionesRepositorio repo = new RecomendacionesRepositorio();
    private final MutableLiveData<Params> paramsLive = new MutableLiveData<>();

    private final LiveData<recurso<List<MediaItem>>> recomendaciones =
            Transformations.switchMap(paramsLive, p ->
                    repo.getRecomendaciones(p.mediaType, p.tmdbId)
            );

    public LiveData<recurso<List<MediaItem>>> getRecomendaciones() {
        return recomendaciones;
    }

    public void cargar(String mediaType, int tmdbId) {
        paramsLive.setValue(new Params(mediaType, tmdbId));  // guarda datos
    }

    private static class Params {
        final String mediaType;
        final int tmdbId;

        Params(String mediaType, int tmdbId) {
            this.mediaType = mediaType;
            this.tmdbId = tmdbId;
        }
    }
}
package com.example.tmdbapp.ui.detalle;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.tmdbapp.data.repositorio.MediaRepositorio;
import com.example.tmdbapp.model.CastItem;
import com.example.tmdbapp.model.MediaDetalle;
import com.example.tmdbapp.util.recurso;

import java.util.List;

public class DetalleViewModel extends ViewModel {

    private final MediaRepositorio repo = new MediaRepositorio();
    private final MutableLiveData<com.example.tmdbapp.util.recurso<List<com.example.tmdbapp.model.CastItem>>> cast = new MutableLiveData<>();
    public LiveData<com.example.tmdbapp.util.recurso<List<com.example.tmdbapp.model.CastItem>>> getCast() { return cast; }

    private final MutableLiveData<recurso<MediaDetalle>> detalle = new MutableLiveData<>();
    private final MutableLiveData<recurso<String>> trailerKey = new MutableLiveData<>();

    public LiveData<recurso<MediaDetalle>> getDetalle() { return detalle; }
    public LiveData<recurso<String>> getTrailerKey() { return trailerKey; }

    public void cargarDetalle(String tipo, int id) {
        repo.cargarDetalle(tipo, id, new MediaRepositorio.DetalleCallback() {
            @Override public void onCargando() { detalle.setValue(recurso.cargando()); }
            @Override public void onExito(MediaDetalle d) { detalle.setValue(recurso.exito(d)); }
            @Override public void onError(String msg) { detalle.setValue(recurso.error(msg)); }
        });
    }

    public void cargarCast(String tipo, int id) {
        repo.cargarCast(tipo, id, new com.example.tmdbapp.data.repositorio.MediaRepositorio.CastCallback() {
            @Override
            public void onCargando() {
                cast.postValue(com.example.tmdbapp.util.recurso.cargando());
            }

            @Override
            public void onExito(List<CastItem> lista) {
                if (lista != null && lista.size() > 15) {
                    lista = lista.subList(0, 15);
                }
                cast.postValue(com.example.tmdbapp.util.recurso.exito(lista));
            }

            @Override
            public void onError(String msg) {
                cast.postValue(com.example.tmdbapp.util.recurso.error(msg));
            }
        });
    }


    public void cargarTrailer(String tipo, int id) {
        repo.cargarTrailerKey(tipo, id, new MediaRepositorio.TrailerCallback() {
            @Override public void onCargando() { trailerKey.setValue(recurso.cargando()); }
            @Override public void onExito(String key) { trailerKey.setValue(recurso.exito(key)); }
            @Override public void onError(String msg) { trailerKey.setValue(recurso.error(msg)); }
        });
    }
}

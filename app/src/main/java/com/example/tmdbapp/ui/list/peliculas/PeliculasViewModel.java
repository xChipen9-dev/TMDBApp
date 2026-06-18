package com.example.tmdbapp.ui.list.peliculas;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.tmdbapp.data.repositorio.MediaRepositorio;
import com.example.tmdbapp.model.MediaItem;
import com.example.tmdbapp.util.recurso;

import java.util.ArrayList;
import java.util.List;

public class PeliculasViewModel extends ViewModel {

    private final MediaRepositorio repo = new MediaRepositorio();

    private final MutableLiveData<recurso<List<MediaItem>>> estado = new MutableLiveData<>();
    public LiveData<recurso<List<MediaItem>>> getEstado() { return estado; }

    private final List<MediaItem> acumulado = new ArrayList<>();
    private int paginaActual = 1;
    private int totalPaginas = 1;
    private boolean cargando = false;

    public void cargarPrimera() {
        acumulado.clear();
        paginaActual = 1;
        totalPaginas = 1;
        cargarPagina(1);
    }

    public void cargarSiguiente() {
        if (cargando) return;
        if (paginaActual >= totalPaginas) return;
        cargarPagina(paginaActual + 1);
    }

    private void cargarPagina(int page) {
        cargando = true;
        estado.setValue(recurso.cargando());

        repo.cargarPopulares("movie", page, new MediaRepositorio.ListaCallback() {
            @Override public void onCargando() {}

            @Override
            public void onExito(List<MediaItem> items, int p, int totalP) {
                paginaActual = p;
                totalPaginas = totalP;
                if (items != null) acumulado.addAll(items);
                estado.setValue(recurso.exito(new ArrayList<>(acumulado)));
                cargando = false;
            }

            @Override
            public void onError(String msg) {
                estado.setValue(recurso.error(msg));
                cargando = false;
            }
        });
    }
}

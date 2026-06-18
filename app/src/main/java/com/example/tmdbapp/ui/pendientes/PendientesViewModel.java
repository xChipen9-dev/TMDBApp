package com.example.tmdbapp.ui.pendientes;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.tmdbapp.data.repositorio.PendientesFirestoreRepositorio;
import com.example.tmdbapp.model.PendientesFirestore;

import java.util.List;

public class PendientesViewModel extends ViewModel {

    private final PendientesFirestoreRepositorio repo = new PendientesFirestoreRepositorio();

    public LiveData<List<PendientesFirestore>> getPendientes() {
        return repo.observePendientes();
    }

    public void remove(String mediaType, int tmdbId, Runnable onOk, java.util.function.Consumer<String> onError) {
        repo.remove(mediaType, tmdbId, onOk, onError);
    }
}
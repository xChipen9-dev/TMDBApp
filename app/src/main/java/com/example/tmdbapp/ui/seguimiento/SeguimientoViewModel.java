package com.example.tmdbapp.ui.seguimiento;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.tmdbapp.data.repositorio.SeguimientoFirestoreRepositorio;
import com.example.tmdbapp.model.SeguimientoFiltro;
import com.example.tmdbapp.model.SeguimientoFirestore;
import com.google.firebase.Timestamp;

import java.util.List;
import java.util.function.Consumer;

public class SeguimientoViewModel extends ViewModel {

    private final SeguimientoFirestoreRepositorio repo = new SeguimientoFirestoreRepositorio();
    private final MutableLiveData<SeguimientoFiltro> filtroLive = new MutableLiveData<>(new SeguimientoFiltro());

    private final LiveData<List<SeguimientoFirestore>> seguimientos =
            Transformations.switchMap(filtroLive, repo::observeFiltered);

    public LiveData<List<SeguimientoFirestore>> getSeguimientos() {
        return seguimientos;
    }

    public void setFiltro(SeguimientoFiltro filtro) {
        filtroLive.setValue(filtro);
    }

    public SeguimientoFiltro getFiltroActual() {
        SeguimientoFiltro f = filtroLive.getValue();
        return f != null ? f : new SeguimientoFiltro();
    }

    public void remove(String docId, Runnable onOk, Consumer<String> onError) {
        repo.remove(docId, onOk, onError);
    }

    public void updateProgreso(String docId, int progreso, Runnable onOk, Consumer<String> onError) {
        repo.updateProgreso(docId, progreso, onOk, onError);
    }

    public void updateHistorial(
            String docId,
            Double rating,
            Timestamp watchDate,
            String comment,
            String memoryImageUrl,
            Runnable onOk,
            Consumer<String> onError
    ) {
        repo.updateHistorial(docId, rating, watchDate, comment, memoryImageUrl, onOk, onError);
    }
}
package com.example.tmdbapp.data.repositorio;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.tmdbapp.data.remoto.RetrofitCliente;
import com.example.tmdbapp.data.remoto.TmdbApi;
import com.example.tmdbapp.model.MediaItem;
import com.example.tmdbapp.model.RespuestaPagina;
import com.example.tmdbapp.util.recurso;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecomendacionesRepositorio {

    private final TmdbApi api;

    public RecomendacionesRepositorio() {
        api = RetrofitCliente.get().create(TmdbApi.class);
    }

    public LiveData<recurso<List<MediaItem>>> getRecomendaciones(String mediaType, int tmdbId) {
        MutableLiveData<recurso<List<MediaItem>>> live = new MutableLiveData<>();
        live.setValue(recurso.cargando());

        Call<RespuestaPagina<MediaItem>> call;

        if ("tv".equals(mediaType)) {
            call = api.getTvRecommendations(tmdbId, "es-ES", 1);
        } else {
            call = api.getMovieRecommendations(tmdbId, "es-ES", 1);
        }

        call.enqueue(new Callback<RespuestaPagina<MediaItem>>() {
            @Override
            public void onResponse(Call<RespuestaPagina<MediaItem>> call,
                                   Response<RespuestaPagina<MediaItem>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    RespuestaPagina<MediaItem> data = response.body();

                    List<MediaItem> lista = data.results != null
                            ? data.results
                            : new ArrayList<>();

                    live.postValue(recurso.exito(lista));
                } else {
                    live.postValue(recurso.error("No se pudieron cargar las recomendaciones"));
                }
            }

            @Override
            public void onFailure(Call<RespuestaPagina<MediaItem>> call, Throwable t) {
                live.postValue(
                        recurso.error(
                                t.getMessage() != null ? t.getMessage() : "Error de red"
                        )
                );
            }
        });

        return live;
    }
}
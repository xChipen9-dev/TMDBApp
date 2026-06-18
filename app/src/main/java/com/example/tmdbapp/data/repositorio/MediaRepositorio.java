package com.example.tmdbapp.data.repositorio;

import android.util.Log;

import com.example.tmdbapp.data.remoto.RetrofitCliente;
import com.example.tmdbapp.data.remoto.TmdbApi;
import com.example.tmdbapp.model.MediaDetalle;
import com.example.tmdbapp.model.MediaItem;
import com.example.tmdbapp.model.RespuestaPagina;
import com.example.tmdbapp.model.VideoItem;
import com.example.tmdbapp.model.VideoRespuesta;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MediaRepositorio {

    private static final String TAG = "TMDB_REPO";
    private final TmdbApi api;

    public MediaRepositorio() {
        api = RetrofitCliente.get().create(TmdbApi.class);
    }
    public interface ListaCallback {
        void onCargando();
        void onExito(List<MediaItem> items, int page, int totalPages);
        void onError(String msg);
    }

    public void cargarPopulares(String tipo, int page, ListaCallback cb) {
        cb.onCargando();

        Call<RespuestaPagina<MediaItem>> call =
                tipo.equals("movie") ? api.getPeliculasPopulares(page) : api.getSeriesPopulares(page);

        call.enqueue(new Callback<RespuestaPagina<MediaItem>>() {
            @Override
            public void onResponse(Call<RespuestaPagina<MediaItem>> call, Response<RespuestaPagina<MediaItem>> res) {
                if (res.isSuccessful() && res.body() != null) {
                    Log.d(TAG, "OK listar " + tipo + " page=" + page + " items=" +
                            (res.body().results != null ? res.body().results.size() : 0));
                    cb.onExito(res.body().results, res.body().page, res.body().total_pages);
                } else {
                    String extra = "";
                    try {
                        if (res.errorBody() != null) extra = res.errorBody().string();
                    } catch (Exception ignored) {}

                    String msg = "HTTP " + res.code() + " (" + tipo + " page=" + page + ") -> " + extra;
                    Log.e(TAG, msg);
                    cb.onError(msg);
                }
            }

            @Override
            public void onFailure(Call<RespuestaPagina<MediaItem>> call, Throwable t) {
                String msg = "FAIL listar " + tipo + " page=" + page + " -> " + t.getMessage();
                Log.e(TAG, msg, t);
                cb.onError(msg);
            }
        });
    }

    public interface DetalleCallback {
        void onCargando();
        void onExito(MediaDetalle detalle);
        void onError(String msg);
    }

    public void cargarDetalle(String tipo, int id, DetalleCallback cb) {
        cb.onCargando();

        Call<MediaDetalle> call =
                tipo.equals("movie") ? api.getDetallePelicula(id) : api.getDetalleSerie(id);

        call.enqueue(new Callback<MediaDetalle>() {
            @Override
            public void onResponse(Call<MediaDetalle> call, Response<MediaDetalle> res) {
                if (res.isSuccessful() && res.body() != null) {
                    Log.d(TAG, "OK detalle " + tipo + " id=" + id);
                    cb.onExito(res.body());
                } else {
                    String extra = "";
                    try {
                        if (res.errorBody() != null) extra = res.errorBody().string();
                    } catch (Exception ignored) {}

                    String msg = "HTTP " + res.code() + " (detalle " + tipo + " id=" + id + ") -> " + extra;
                    Log.e(TAG, msg);
                    cb.onError(msg);
                }
            }

            @Override
            public void onFailure(Call<MediaDetalle> call, Throwable t) {
                String msg = "FAIL detalle " + tipo + " id=" + id + " -> " + t.getMessage();
                Log.e(TAG, msg, t);
                cb.onError(msg);
            }
        });
    }

    public interface TrailerCallback {
        void onCargando();
        void onExito(String youtubeKey);
        void onError(String msg);
    }

    public interface CastCallback {
        void onCargando();
        void onExito(List<com.example.tmdbapp.model.CastItem> cast);
        void onError(String msg);
    }

    public void cargarCast(String tipo, int id, CastCallback cb) {
        cb.onCargando();

        Call<com.example.tmdbapp.model.CreditsRespuesta> call =
                tipo.equals("movie") ? api.getCreditsPelicula(id) : api.getCreditsSerie(id);

        call.enqueue(new Callback<com.example.tmdbapp.model.CreditsRespuesta>() {
            @Override
            public void onResponse(Call<com.example.tmdbapp.model.CreditsRespuesta> call,
                                   Response<com.example.tmdbapp.model.CreditsRespuesta> res) {

                if (res.isSuccessful() && res.body() != null) {
                    List<com.example.tmdbapp.model.CastItem> cast = res.body().cast;
                    cb.onExito(cast);
                } else {
                    cb.onError("Credits inválidos: " + res.code());
                }
            }

            @Override
            public void onFailure(Call<com.example.tmdbapp.model.CreditsRespuesta> call, Throwable t) {
                cb.onError(t.getMessage());
            }
        });
    }

    public void cargarTrailerKey(String tipo, int id, TrailerCallback cb) {
        cb.onCargando();

        Call<VideoRespuesta> call =
                tipo.equals("movie") ? api.getVideosPelicula(id) : api.getVideosSerie(id);

        call.enqueue(new Callback<VideoRespuesta>() {
            @Override
            public void onResponse(Call<VideoRespuesta> call, Response<VideoRespuesta> res) {
                if (!res.isSuccessful() || res.body() == null) {
                    String extra = "";
                    try {
                        if (res.errorBody() != null) extra = res.errorBody().string();
                    } catch (Exception ignored) {}

                    String msg = "HTTP " + res.code() + " (videos " + tipo + " id=" + id + ") -> " + extra;
                    Log.e(TAG, msg);
                    cb.onError(msg);
                    return;
                }

                String key = null;
                String teaserKey = null;

                if (res.body().results != null) {
                    for (VideoItem v : res.body().results) {
                        if (!"YouTube".equalsIgnoreCase(v.site)) continue;

                        if ("Trailer".equalsIgnoreCase(v.type)) {
                            key = v.key;
                            break;
                        }

                        if (teaserKey == null && "Teaser".equalsIgnoreCase(v.type)) {
                            teaserKey = v.key;
                        }
                    }
                }

                if (key == null) key = teaserKey;

                Log.d(TAG, "OK videos " + tipo + " id=" + id + " trailerKey=" + key);
                cb.onExito(key);
            }

            @Override
            public void onFailure(Call<VideoRespuesta> call, Throwable t) {
                String msg = "FAIL videos " + tipo + " id=" + id + " -> " + t.getMessage();
                Log.e(TAG, msg, t);
                cb.onError(msg);
            }
        });
    }
}

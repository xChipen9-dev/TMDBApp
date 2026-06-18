package com.example.tmdbapp.data.remoto;

import com.example.tmdbapp.model.MediaDetalle;
import com.example.tmdbapp.model.MediaItem;
import com.example.tmdbapp.model.RespuestaPagina;
import com.example.tmdbapp.model.VideoRespuesta;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbApi {

    @GET("movie/popular")
    Call<RespuestaPagina<MediaItem>> getPeliculasPopulares(@Query("page") int page);

    @GET("tv/popular")
    Call<RespuestaPagina<MediaItem>> getSeriesPopulares(@Query("page") int page);

    @GET("movie/{id}")
    Call<MediaDetalle> getDetallePelicula(@Path("id") int id);

    @GET("tv/{id}")
    Call<MediaDetalle> getDetalleSerie(@Path("id") int id);

    @GET("movie/{id}/videos")
    Call<VideoRespuesta> getVideosPelicula(@Path("id") int id);

    @GET("tv/{id}/videos")
    Call<VideoRespuesta> getVideosSerie(@Path("id") int id);

    @GET("movie/{id}/credits")
    Call<com.example.tmdbapp.model.CreditsRespuesta> getCreditsPelicula(@Path("id") int id);

    @GET("tv/{id}/credits")
    Call<com.example.tmdbapp.model.CreditsRespuesta> getCreditsSerie(@Path("id") int id);

    @GET("movie/{movie_id}/recommendations")
    Call<RespuestaPagina<MediaItem>> getMovieRecommendations(
            @Path("movie_id") int movieId,
            @Query("language") String language,
            @Query("page") int page
    );

    @GET("tv/{tv_id}/recommendations")
    Call<RespuestaPagina<MediaItem>> getTvRecommendations(
            @Path("tv_id") int tvId,
            @Query("language") String language,
            @Query("page") int page
    );
}

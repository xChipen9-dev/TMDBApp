package com.example.tmdbapp.data.remoto;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class Autenticador implements Interceptor {

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();

        Request request = original.newBuilder()
                .header("Authorization", "Bearer " + TmdbConfig.BEARER_TOKEN)
                .header("Accept", "application/json")
                .build();

        return chain.proceed(request);
    }
}

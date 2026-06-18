package com.example.tmdbapp.data.remoto;

import java.io.IOException;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

import com.example.tmdbapp.AppCtx;
import com.example.tmdbapp.data.settings.SettingsRepositorio;

public class IdiomaInterceptor implements Interceptor {

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();

        String lang = SettingsRepositorio.DEFAULT_LANG;
        if (AppCtx.get() != null) {
            lang = new SettingsRepositorio(AppCtx.get()).getLanguage();
        }

        HttpUrl newUrl = original.url().newBuilder()
                .setQueryParameter("language", lang)
                .build();

        Request request = original.newBuilder()
                .url(newUrl)
                .build();

        return chain.proceed(request);
    }
}

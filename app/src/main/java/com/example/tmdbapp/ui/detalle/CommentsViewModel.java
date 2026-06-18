package com.example.tmdbapp.ui.detalle;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.tmdbapp.data.repositorio.CommentsRepositorio;
import com.example.tmdbapp.model.CommentItem;

import java.util.List;
import java.util.function.Consumer;

public class CommentsViewModel extends ViewModel {

    private final CommentsRepositorio repo = new CommentsRepositorio();

    public LiveData<List<CommentItem>> observe(String mediaType, int tmdbId) {
        return repo.observe(mediaType, tmdbId);
    }

    public void send(String mediaType, int tmdbId, String userName, String msg,
                     Runnable onOk, Consumer<String> onError) {
        repo.send(mediaType, tmdbId, userName, msg)
                .addOnSuccessListener(v -> {
                    if (onOk != null) onOk.run();
                })
                .addOnFailureListener(e -> {
                    if (onError != null) onError.accept(e.getMessage());
                });
    }
}
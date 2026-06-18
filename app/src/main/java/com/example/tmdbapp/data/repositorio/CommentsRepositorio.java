package com.example.tmdbapp.data.repositorio;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.tmdbapp.model.CommentItem;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommentsRepositorio {

    private final FirebaseFirestore fs = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private String mediaKey(String mediaType, int tmdbId) {
        return mediaType + "_" + tmdbId;
    }

    public LiveData<List<CommentItem>> observe(String mediaType, int tmdbId) {
        MutableLiveData<List<CommentItem>> live = new MutableLiveData<>(new ArrayList<>());

        fs.collection("multimedia")
                .document(mediaKey(mediaType, tmdbId))
                .collection("comments")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, err) -> {
                    List<CommentItem> out = new ArrayList<>();
                    if (snap != null) {
                        for (DocumentSnapshot d : snap.getDocuments()) {
                            Timestamp ts = d.getTimestamp("createdAt");
                            long millis = ts != null ? ts.toDate().getTime() : 0L;

                            out.add(new CommentItem(
                                    d.getString("uid"),
                                    d.getString("userName"),
                                    d.getString("message"),
                                    millis
                            ));
                        }
                    }
                    live.postValue(out);
                });

        return live;
    }

    public Task<Void> send(String mediaType, int tmdbId, String userName, String message) {
        if (auth.getCurrentUser() == null) throw new IllegalStateException("No logueado");

        Map<String, Object> data = new HashMap<>();
        data.put("uid", auth.getCurrentUser().getUid());
        data.put("userName", userName);
        data.put("message", message);
        data.put("createdAt", FieldValue.serverTimestamp());

        return fs.collection("multimedia")
                .document(mediaKey(mediaType, tmdbId))
                .collection("comments")
                .document()
                .set(data);
    }
}
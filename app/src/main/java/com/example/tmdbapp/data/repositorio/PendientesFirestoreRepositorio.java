package com.example.tmdbapp.data.repositorio;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.tmdbapp.model.MediaItem;
import com.example.tmdbapp.model.PendientesFirestore;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PendientesFirestoreRepositorio {

    public interface ToggleCallback {
        void onResult(boolean added);
        void onError(String msg);
    }

    private final FirebaseFirestore fs = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private String uidOrThrow() {
        if (auth.getCurrentUser() == null) throw new IllegalStateException("Debes iniciar sesión");
        return auth.getCurrentUser().getUid();
    }

    private String docId(String mediaType, int tmdbId) {
        return mediaType + "_" + tmdbId;
    }

    public void toggle(String mediaType, MediaItem item, ToggleCallback cb) {
        if (item == null) return;

        String uid;
        try {
            uid = uidOrThrow();
        } catch (Exception e) {
            if (cb != null) cb.onError(e.getMessage());
            return;
        }

        DocumentReference ref = fs.collection("users")
                .document(uid)
                .collection("pendientes")
                .document(docId(mediaType, item.id));

        ref.get().addOnSuccessListener(snap -> {
            if (snap.exists()) {
                ref.delete()
                        .addOnSuccessListener(v -> {
                            if (cb != null) cb.onResult(false);
                        })
                        .addOnFailureListener(e -> {
                            if (cb != null) cb.onError(e.getMessage());
                        });
            } else {
                Map<String, Object> data = new HashMap<>();
                data.put("tmdbId", item.id);
                data.put("mediaType", mediaType);
                data.put("titulo", item.getTituloVisible());
                data.put("posterUrl", item.poster_path);
                data.put("year", item.getYear());
                data.put("createdAt", FieldValue.serverTimestamp());

                ref.set(data)
                        .addOnSuccessListener(v -> {
                            if (cb != null) cb.onResult(true);
                        })
                        .addOnFailureListener(e -> {
                            if (cb != null) cb.onError(e.getMessage());
                        });
            }
        }).addOnFailureListener(e -> {
            if (cb != null) cb.onError(e.getMessage());
        });
    }

    public LiveData<List<PendientesFirestore>> observePendientes() {
        MutableLiveData<List<PendientesFirestore>> live = new MutableLiveData<>(new ArrayList<>());

        String uid;
        try {
            uid = uidOrThrow();
        } catch (Exception e) {
            return live;
        }

        fs.collection("users")
                .document(uid)
                .collection("pendientes")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, err) -> {
                    List<PendientesFirestore> out = new ArrayList<>();
                    if (snap != null) {
                        for (DocumentSnapshot d : snap.getDocuments()) {
                            Long idLong = d.getLong("tmdbId");
                            String mediaType = d.getString("mediaType");
                            String titulo = d.getString("titulo");
                            String posterUrl = d.getString("posterUrl");
                            String year = d.getString("year");

                            out.add(new PendientesFirestore(
                                    idLong != null ? idLong.intValue() : 0,
                                    mediaType != null ? mediaType : "",
                                    titulo != null ? titulo : "",
                                    posterUrl != null ? posterUrl : "",
                                    year != null ? year : ""
                            ));
                        }
                    }
                    live.postValue(out);
                });

        return live;
    }

    public void remove(String mediaType, int tmdbId, Runnable onOk, java.util.function.Consumer<String> onError) {
        String uid;
        try {
            uid = uidOrThrow();
        } catch (Exception e) {
            if (onError != null) onError.accept(e.getMessage());
            return;
        }

        fs.collection("users")
                .document(uid)
                .collection("pendientes")
                .document(docId(mediaType, tmdbId))
                .delete()
                .addOnSuccessListener(v -> {
                    if (onOk != null) onOk.run();
                })
                .addOnFailureListener(e -> {
                    if (onError != null) onError.accept(e.getMessage());
                });
    }
}
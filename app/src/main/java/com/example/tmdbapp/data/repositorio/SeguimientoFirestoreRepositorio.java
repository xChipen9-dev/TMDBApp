package com.example.tmdbapp.data.repositorio;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.tmdbapp.model.SeguimientoFiltro;
import com.example.tmdbapp.model.SeguimientoFirestore;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class SeguimientoFirestoreRepositorio {

    public interface ToggleCallback {
        void onResult(boolean added);
        void onError(String msg);
    }


    private final FirebaseFirestore fs = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private FirebaseUser getUser() {
        return auth.getCurrentUser();
    }

    private String buildDocId(String mediaType, int tmdbId) {
        return mediaType + "_" + tmdbId;
    }

    public void toggle(String mediaType, int tmdbId, String titulo, String posterUrl, ToggleCallback cb) {
        FirebaseUser user = getUser();
        if (user == null) {
            if (cb != null) cb.onError("Debes iniciar sesión");
            return;
        }

        String uid = user.getUid();
        String docId = buildDocId(mediaType, tmdbId);

        fs.collection("users")
                .document(uid)
                .collection("seguimiento")
                .document(docId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        fs.collection("users")
                                .document(uid)
                                .collection("seguimiento")
                                .document(docId)
                                .delete()
                                .addOnSuccessListener(unused -> {
                                    if (cb != null) cb.onResult(false);
                                })
                                .addOnFailureListener(e -> {
                                    if (cb != null) cb.onError(e.getMessage());
                                });
                    } else {
                        Map<String, Object> data = new HashMap<>();
                        data.put("tmdbId", tmdbId);
                        data.put("mediaType", mediaType);
                        data.put("titulo", titulo == null ? "" : titulo);
                        data.put("posterUrl", posterUrl == null ? "" : posterUrl);
                        data.put("progreso", 0);
                        data.put("rating", 0.0);
                        data.put("comment", "");
                        data.put("memoryImageUrl", "");
                        data.put("watchDate", null);
                        data.put("updatedAt", FieldValue.serverTimestamp());

                        fs.collection("users")
                                .document(uid)
                                .collection("seguimiento")
                                .document(docId)
                                .set(data)
                                .addOnSuccessListener(unused -> {
                                    if (cb != null) cb.onResult(true);
                                })
                                .addOnFailureListener(e -> {
                                    if (cb != null) cb.onError(e.getMessage());
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    if (cb != null) cb.onError(e.getMessage());
                });
    }

    public LiveData<List<SeguimientoFirestore>> observeAll() {
        MutableLiveData<List<SeguimientoFirestore>> live = new MutableLiveData<>(new ArrayList<>());

        FirebaseUser user = getUser();
        if (user == null) {
            live.setValue(new ArrayList<>());
            return live;
        }

        fs.collection("users")
                .document(user.getUid())
                .collection("seguimiento")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    List<SeguimientoFirestore> lista = new ArrayList<>();

                    if (error != null || value == null) {
                        live.postValue(lista);
                        return;
                    }

                    for (DocumentSnapshot doc : value.getDocuments()) {
                        SeguimientoFirestore s = doc.toObject(SeguimientoFirestore.class);
                        if (s != null) {
                            s.docId = doc.getId();
                            lista.add(s);
                        }
                    }

                    live.postValue(lista);
                });

        return live;
    }

    public LiveData<List<SeguimientoFirestore>> observeFiltered(SeguimientoFiltro filtro) {
        MutableLiveData<List<SeguimientoFirestore>> live = new MutableLiveData<>(new ArrayList<>());

        FirebaseUser user = getUser();
        if (user == null) {
            live.setValue(new ArrayList<>());
            return live;
        }

        Query query = fs.collection("users")
                .document(user.getUid())
                .collection("seguimiento");

        if (filtro != null) {
            if (filtro.fechaDesde != null) {
                query = query.whereGreaterThanOrEqualTo("watchDate", filtro.fechaDesde);
            }
            if (filtro.fechaHasta != null) {
                query = query.whereLessThanOrEqualTo("watchDate", filtro.fechaHasta);
            }
            if (filtro.ratingMin != null) {
                query = query.whereGreaterThanOrEqualTo("rating", filtro.ratingMin);
            }
            if (filtro.ratingMax != null) {
                query = query.whereLessThanOrEqualTo("rating", filtro.ratingMax);
            }

            String orderField = ("rating".equals(filtro.orderBy)) ? "rating" : "updatedAt";
            Query.Direction direction = filtro.ascending
                    ? Query.Direction.ASCENDING
                    : Query.Direction.DESCENDING;

            query = query.orderBy(orderField, direction);
        } else {
            query = query.orderBy("updatedAt", Query.Direction.DESCENDING);
        }

        query.addSnapshotListener((value, error) -> {
            List<SeguimientoFirestore> lista = new ArrayList<>();

            if (error != null || value == null) {
                live.postValue(lista);
                return;
            }

            String texto = (filtro != null && filtro.texto != null)
                    ? filtro.texto.trim().toLowerCase()
                    : "";

            for (DocumentSnapshot doc : value.getDocuments()) {
                SeguimientoFirestore s = doc.toObject(SeguimientoFirestore.class);
                if (s != null) {
                    s.docId = doc.getId();

                    if (texto.isEmpty()) {
                        lista.add(s);
                    } else {
                        String titulo = s.titulo != null ? s.titulo.toLowerCase() : "";
                        if (titulo.contains(texto)) {
                            lista.add(s);
                        }
                    }
                }
            }

            live.postValue(lista);
        });

        return live;
    }

    public void remove(String docId, Runnable onOk, Consumer<String> onError) {
        FirebaseUser user = getUser();
        if (user == null) {
            if (onError != null) onError.accept("Debes iniciar sesión");
            return;
        }

        fs.collection("users")
                .document(user.getUid())
                .collection("seguimiento")
                .document(docId)
                .delete()
                .addOnSuccessListener(unused -> {
                    if (onOk != null) onOk.run();
                })
                .addOnFailureListener(e -> {
                    if (onError != null) onError.accept(e.getMessage());
                });
    }

    public void updateProgreso(String docId, int progreso, Runnable onOk, Consumer<String> onError) {
        FirebaseUser user = getUser();
        if (user == null) {
            if (onError != null) onError.accept("Debes iniciar sesión");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("progreso", progreso);
        data.put("updatedAt", FieldValue.serverTimestamp());

        fs.collection("users")
                .document(user.getUid())
                .collection("seguimiento")
                .document(docId)
                .update(data)
                .addOnSuccessListener(unused -> {
                    if (onOk != null) onOk.run();
                })
                .addOnFailureListener(e -> {
                    if (onError != null) onError.accept(e.getMessage());
                });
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
        FirebaseUser user = getUser();
        if (user == null) {
            if (onError != null) onError.accept("Debes iniciar sesión");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("rating", rating != null ? rating : 0.0);
        data.put("watchDate", watchDate);
        data.put("comment", comment != null ? comment : "");
        data.put("memoryImageUrl", memoryImageUrl != null ? memoryImageUrl : "");
        data.put("updatedAt", FieldValue.serverTimestamp());

        fs.collection("users")
                .document(user.getUid())
                .collection("seguimiento")
                .document(docId)
                .update(data)
                .addOnSuccessListener(unused -> {
                    if (onOk != null) onOk.run();
                })
                .addOnFailureListener(e -> {
                    if (onError != null) onError.accept(e.getMessage());
                });
    }

    public void exists(String mediaType, int tmdbId, Consumer<Boolean> onResult, Consumer<String> onError) {
        FirebaseUser user = getUser();
        if (user == null) {
            if (onResult != null) onResult.accept(false);
            return;
        }

        String docId = buildDocId(mediaType, tmdbId);

        fs.collection("users")
                .document(user.getUid())
                .collection("seguimiento")
                .document(docId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (onResult != null) onResult.accept(snapshot.exists());
                })
                .addOnFailureListener(e -> {
                    if (onError != null) onError.accept(e.getMessage());
                });
    }
}
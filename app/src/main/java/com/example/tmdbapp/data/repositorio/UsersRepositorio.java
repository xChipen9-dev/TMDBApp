package com.example.tmdbapp.data.repositorio;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class UsersRepositorio {

    public static final String DEFAULT_AVATAR = "avatar_default";

    private final FirebaseFirestore fs = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private String uidOrThrow() {
        if (auth.getCurrentUser() == null) throw new IllegalStateException("No logueado");
        return auth.getCurrentUser().getUid();
    }

    public Task<Void> saveDisplayName(String name) {
        String uid = uidOrThrow();
        Map<String, Object> data = new HashMap<>();
        data.put("displayName", name);
        data.put("email", auth.getCurrentUser().getEmail());
        data.put("updatedAt", FieldValue.serverTimestamp());
        data.put("avatar", DEFAULT_AVATAR);
        return fs.collection("users").document(uid).set(data, SetOptions.merge());
    }

    public Task<Void> saveAvatar(String avatarName) {
        String uid = uidOrThrow();
        Map<String, Object> data = new HashMap<>();
        data.put("avatar", avatarName != null && !avatarName.trim().isEmpty() ? avatarName : DEFAULT_AVATAR);
        data.put("photoUrl", "");
        data.put("updatedAt", FieldValue.serverTimestamp());
        return fs.collection("users").document(uid).set(data, SetOptions.merge());
    }

    public Task<Void> savePhotoUrl(String photoUrl) {
        String uid = uidOrThrow();
        Map<String, Object> data = new HashMap<>();
        data.put("photoUrl", photoUrl != null ? photoUrl : "");
        data.put("updatedAt", FieldValue.serverTimestamp());
        return fs.collection("users").document(uid).set(data, SetOptions.merge());
    }

    public Task<Void> clearPhotoAndSetDefaultAvatar() {
        String uid = uidOrThrow();
        Map<String, Object> data = new HashMap<>();
        data.put("photoUrl", "");
        data.put("avatar", DEFAULT_AVATAR);
        data.put("updatedAt", FieldValue.serverTimestamp());
        return fs.collection("users").document(uid).set(data, SetOptions.merge());
    }

    public LiveData<String> observeDisplayName() {
        MutableLiveData<String> live = new MutableLiveData<>("");
        String uid;
        try {
            uid = uidOrThrow();
        } catch (Exception e) {
            return live;
        }

        fs.collection("users").document(uid)
                .addSnapshotListener((snap, err) -> {
                    if (snap == null) {
                        live.postValue("");
                        return;
                    }
                    live.postValue(snap.getString("displayName"));
                });

        return live;
    }

    public LiveData<String> observeAvatar() {
        MutableLiveData<String> live = new MutableLiveData<>(DEFAULT_AVATAR);
        String uid;
        try {
            uid = uidOrThrow();
        } catch (Exception e) {
            return live;
        }

        fs.collection("users").document(uid)
                .addSnapshotListener((snap, err) -> {
                    if (snap == null) {
                        live.postValue(DEFAULT_AVATAR);
                        return;
                    }

                    String avatar = snap.getString("avatar");
                    if (avatar == null || avatar.trim().isEmpty()) {
                        avatar = DEFAULT_AVATAR;
                    }
                    live.postValue(avatar);
                });

        return live;
    }

    public LiveData<String> observePhotoUrl() {
        MutableLiveData<String> live = new MutableLiveData<>("");
        String uid;
        try {
            uid = uidOrThrow();
        } catch (Exception e) {
            return live;
        }

        fs.collection("users").document(uid)
                .addSnapshotListener((snap, err) -> {
                    if (snap == null) {
                        live.postValue("");
                        return;
                    }

                    String photoUrl = snap.getString("photoUrl");
                    live.postValue(photoUrl != null ? photoUrl : "");
                });

        return live;
    }
}
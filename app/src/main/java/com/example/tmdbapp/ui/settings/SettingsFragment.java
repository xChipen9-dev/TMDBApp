package com.example.tmdbapp.ui.settings;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.tmdbapp.R;
import com.example.tmdbapp.data.repositorio.UsersRepositorio;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class SettingsFragment extends Fragment {

    private static final String[] AVATARS = {
            "avatar_default",
            "avatar_h1",
            "avatar_h2",
            "avatar_h3",
            "avatar_h4",
            "avatar_m1",
            "avatar_m2",
            "avatar_m3",
            "avatar_m4"
    };

    private SettingsViewModel vm;
    private AppCompatImageView imgProfile;
    private Uri selectedImageUri;
    private String currentPhotoUrl = "";
    private final UsersRepositorio usersRepo = new UsersRepositorio();

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;

                    if (isAdded()) {
                        Glide.with(requireContext())
                                .load(uri)
                                .placeholder(R.drawable.avatar_default)
                                .error(R.drawable.avatar_default)
                                .into(imgProfile);
                    }

                    subirImagenPerfil(uri);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_settings, container, false);
        vm = new ViewModelProvider(this).get(SettingsViewModel.class);

        imgProfile = v.findViewById(R.id.imgProfileSettings);
        MaterialButton btnPickProfile = v.findViewById(R.id.btnPickProfileImage);
        MaterialButton btnRemoveProfile = v.findViewById(R.id.btnRemoveProfileImage);

        TextInputEditText edtName = v.findViewById(R.id.edtName);
        Spinner spLang = v.findViewById(R.id.spLang);
        SwitchMaterial swWifi = v.findViewById(R.id.swWifiOnly);
        SwitchMaterial swDark = v.findViewById(R.id.swDarkMode);

        MaterialButton btnSave = v.findViewById(R.id.btnSave);
        MaterialButton btnReset = v.findViewById(R.id.btnReset);

        String[] labels = {"Español (es-ES)", "Inglés (en-US)", "Francés (fr-FR)", "Alemán (de-DE)"};
        String[] values = {"es-ES", "en-US", "fr-FR", "de-DE"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.item_spinner_tmdb,
                labels
        );
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown_tmdb);
        spLang.setAdapter(adapter);

        vm.observeName().observe(getViewLifecycleOwner(), name -> {
            if (name != null) {
                edtName.setText(name);
            }
        });

        vm.observePhotoUrl().observe(getViewLifecycleOwner(), photoUrl -> {
            currentPhotoUrl = photoUrl != null ? photoUrl : "";

            if (!isAdded()) return;

            if (!currentPhotoUrl.trim().isEmpty()) {
                Glide.with(requireContext())
                        .load(currentPhotoUrl)
                        .placeholder(R.drawable.avatar_default)
                        .error(R.drawable.avatar_default)
                        .into(imgProfile);
            } else {
                vm.observeAvatar().observe(getViewLifecycleOwner(), avatarName -> {
                    if (!isAdded()) return;
                    imgProfile.setImageResource(getAvatarResId(avatarName));
                });
            }
        });

        swWifi.setChecked(vm.getWifiOnly());
        swDark.setChecked(vm.getDark());

        String currentLang = vm.getLang();
        int idx = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equalsIgnoreCase(currentLang)) {
                idx = i;
                break;
            }
        }
        spLang.setSelection(idx);

        imgProfile.setOnClickListener(view -> mostrarSelectorAvatarVisual());

        btnPickProfile.setOnClickListener(view -> pickImageLauncher.launch("image/*"));

        btnRemoveProfile.setOnClickListener(view -> vm.clearPhotoAndSetDefaultAvatar(
                () -> {
                    if (getContext() != null) {
                        new MaterialAlertDialogBuilder(requireContext())
                                .setTitle("Foto eliminada")
                                .setMessage("Se ha quitado la foto de perfil y se ha restaurado.")
                                .setPositiveButton("OK", null)
                                .show();
                    }
                },
                err -> {
                    if (getContext() != null) {
                        new MaterialAlertDialogBuilder(requireContext())
                                .setTitle("Error")
                                .setMessage(err)
                                .setPositiveButton("OK", null)
                                .show();
                    }
                }
        ));

        btnSave.setOnClickListener(view -> {
            String name = edtName.getText() != null ? edtName.getText().toString().trim() : "";
            String lang = values[spLang.getSelectedItemPosition()];
            boolean wifiOnly = swWifi.isChecked();
            boolean dark = swDark.isChecked();

            vm.saveDisplayName(
                    name,
                    () -> {
                        vm.savePrefs(lang, wifiOnly, dark);

                        AppCompatDelegate.setDefaultNightMode(
                                dark ? AppCompatDelegate.MODE_NIGHT_YES
                                        : AppCompatDelegate.MODE_NIGHT_NO
                        );

                        if (getContext() != null) {
                            new MaterialAlertDialogBuilder(requireContext())
                                    .setTitle("Guardado")
                                    .setMessage("Preferencias guardadas correctamente.")
                                    .setPositiveButton("OK", null)
                                    .show();
                        }
                    },
                    err -> {
                        if (getContext() != null) {
                            new MaterialAlertDialogBuilder(requireContext())
                                    .setTitle("Error")
                                    .setMessage(err)
                                    .setPositiveButton("OK", null)
                                    .show();
                        }
                    }
            );
        });

        btnReset.setOnClickListener(view -> {
            vm.resetPrefs();

            edtName.setText("");
            spLang.setSelection(0);
            swWifi.setChecked(false);
            swDark.setChecked(false);

            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

            if (getContext() != null) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Reset")
                        .setMessage("Preferencias locales reseteadas. El nombre volverá a cargarse desde Firestore.")
                        .setPositiveButton("OK", null)
                        .show();
            }
        });

        return v;
    }

    private void mostrarSelectorAvatarVisual() {
        BottomSheetDialog avatarDialog = new BottomSheetDialog(requireContext());
        View avatarView = getLayoutInflater().inflate(R.layout.sheet_selector_avatar, null);
        avatarDialog.setContentView(avatarView);

        int[] avatarIds = {
                R.id.avatar0,
                R.id.avatar1,
                R.id.avatar2,
                R.id.avatar3,
                R.id.avatar4,
                R.id.avatar5,
                R.id.avatar6,
                R.id.avatar7,
                R.id.avatar8
        };

        for (int i = 0; i < avatarIds.length; i++) {
            View avatarCard = avatarView.findViewById(avatarIds[i]);
            String avatarName = AVATARS[i];

            avatarCard.setOnClickListener(v -> {
                usersRepo.saveAvatar(avatarName)
                        .addOnSuccessListener(unused -> {
                            if (getContext() != null) {
                                new MaterialAlertDialogBuilder(requireContext())
                                        .setTitle("Avatar actualizado")
                                        .setMessage("Se ha aplicado el avatar seleccionado.")
                                        .setPositiveButton("OK", null)
                                        .show();
                            }
                            avatarDialog.dismiss();
                        })
                        .addOnFailureListener(e -> {
                            if (getContext() != null) {
                                new MaterialAlertDialogBuilder(requireContext())
                                        .setTitle("Error")
                                        .setMessage(e.getMessage())
                                        .setPositiveButton("OK", null)
                                        .show();
                            }
                        });
            });
        }

        avatarDialog.show();
    }

    private void subirImagenPerfil(Uri uri) {
        String path = "profile_images/" + System.currentTimeMillis() + ".jpg";

        StorageReference ref = FirebaseStorage.getInstance()
                .getReference()
                .child(path);

        ref.putFile(uri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null) {
                        throw task.getException();
                    }
                    return ref.getDownloadUrl();
                })
                .addOnSuccessListener(downloadUri -> vm.savePhotoUrl(
                        downloadUri.toString(),
                        () -> {
                            if (getContext() != null) {
                                new MaterialAlertDialogBuilder(requireContext())
                                        .setTitle("Foto actualizada")
                                        .setMessage("Tu foto de perfil se ha guardado correctamente.")
                                        .setPositiveButton("OK", null)
                                        .show();
                            }
                        },
                        err -> {
                            if (getContext() != null) {
                                new MaterialAlertDialogBuilder(requireContext())
                                        .setTitle("Error")
                                        .setMessage(err)
                                        .setPositiveButton("OK", null)
                                        .show();
                            }
                        }
                ))
                .addOnFailureListener(e -> {
                    if (getContext() != null) {
                        new MaterialAlertDialogBuilder(requireContext())
                                .setTitle("Error")
                                .setMessage("No se pudo subir la imagen: " + e.getMessage())
                                .setPositiveButton("OK", null)
                                .show();
                    }
                });
    }

    private int getAvatarResId(String avatarName) {
        if (avatarName == null || avatarName.trim().isEmpty()) {
            return R.drawable.avatar_default;
        }

        int resId = requireContext().getResources()
                .getIdentifier(avatarName, "drawable", requireContext().getPackageName());

        return resId != 0 ? resId : R.drawable.avatar_default;
    }
}
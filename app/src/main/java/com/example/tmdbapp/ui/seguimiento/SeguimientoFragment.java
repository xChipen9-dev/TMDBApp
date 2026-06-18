package com.example.tmdbapp.ui.seguimiento;

import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tmdbapp.R;
import com.example.tmdbapp.model.SeguimientoFiltro;
import com.example.tmdbapp.model.SeguimientoFirestore;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Calendar;
import java.util.Locale;

public class SeguimientoFragment extends Fragment {

    private SeguimientoViewModel vm;
    private SeguimientoAdaptador adapter;

    private TextInputEditText edtBuscar;
    private MaterialButton btnFiltros;
    private RecyclerView rv;
    private View empty;
    private View btnExplorar;

    private SeguimientoFirestore seguimientoSeleccionado;
    private Uri selectedMemoryImageUri;
    private String currentMemoryImageUrl = "";

    private EditText dialogEdtWatchDate;
    private EditText dialogEdtRating;
    private EditText dialogEdtCommentHistory;
    private ImageView dialogImgMemoryPreview;
    private View dialogEmptyMemoryState;
    private MaterialButton dialogBtnPickMemoryImage;
    private MaterialButton dialogBtnRemoveMemoryImage;

    private final ActivityResultLauncher<String> pickMemoryImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedMemoryImageUri = uri;
                    pintarPreviewMemoria(uri.toString());
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_seguimiento, container, false);

        edtBuscar = v.findViewById(R.id.edtBuscarSeguimiento);
        btnFiltros = v.findViewById(R.id.btnFiltrosSeguimiento);
        rv = v.findViewById(R.id.recyclerSeguimiento);
        empty = v.findViewById(R.id.emptySeguimiento);
        btnExplorar = v.findViewById(R.id.btnExplorar);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        vm = new ViewModelProvider(this).get(SeguimientoViewModel.class);

        NavController navController =
                Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);

        adapter = new SeguimientoAdaptador(new SeguimientoAdaptador.OnClick() {
            @Override
            public void onRemove(SeguimientoFirestore e) {
                vm.remove(
                        e.docId,
                        () -> { },
                        msg -> {
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Error: " + msg, Toast.LENGTH_SHORT).show();
                            }
                        }
                );
            }

            @Override
            public void onOpen(SeguimientoFirestore e) {
                Bundle b = new Bundle();
                b.putInt("id", e.tmdbId);
                b.putString("mediaType", e.mediaType);
                navController.navigate(R.id.detalleFragment, b);
            }

            @Override
            public void onLongOpen(SeguimientoFirestore e) {
                mostrarDialogoHistorial(e);
            }

            @Override
            public void onProgreso(SeguimientoFirestore e) {
                mostrarDialogoProgreso(e);
            }
        });

        rv.setAdapter(adapter);

        vm.getSeguimientos().observe(getViewLifecycleOwner(), list -> {
            boolean isEmpty = (list == null || list.isEmpty());

            empty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rv.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

            adapter.submit(list);
        });

        edtBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                SeguimientoFiltro filtro = vm.getFiltroActual();
                filtro.texto = s != null ? s.toString().trim() : "";
                vm.setFiltro(filtro);
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        btnFiltros.setOnClickListener(view -> mostrarDialogoFiltros());

        if (btnExplorar != null) {
            btnExplorar.setOnClickListener(view ->
                    navController.navigate(R.id.listFragment)
            );
        }

        return v;
    }

    private void mostrarDialogoProgreso(SeguimientoFirestore e) {
        View v = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_progreso_seguimiento, null);

        Slider slider = v.findViewById(R.id.sliderProgreso);
        slider.setValue(e.progreso);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(e.titulo != null ? e.titulo : "Progreso")
                .setView(v)
                .setPositiveButton("Guardar", (d, w) -> {
                    int nuevo = (int) slider.getValue();

                    vm.updateProgreso(
                            e.docId,
                            nuevo,
                            () -> { },
                            msg -> {
                                if (getContext() != null) {
                                    Toast.makeText(getContext(), "Error: " + msg, Toast.LENGTH_SHORT).show();
                                }
                            }
                    );
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoHistorial(SeguimientoFirestore e) {
        seguimientoSeleccionado = e;
        selectedMemoryImageUri = null;
        currentMemoryImageUrl = e.memoryImageUrl != null ? e.memoryImageUrl : "";

        View v = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialogo_historial_seguimiento, null);

        dialogEdtWatchDate = v.findViewById(R.id.edtWatchDate);
        dialogEdtRating = v.findViewById(R.id.edtRating);
        dialogEdtCommentHistory = v.findViewById(R.id.edtCommentHistory);
        dialogImgMemoryPreview = v.findViewById(R.id.imgMemoryPreview);
        dialogEmptyMemoryState = v.findViewById(R.id.emptyMemoryState);
        dialogBtnPickMemoryImage = v.findViewById(R.id.btnPickMemoryImage);
        dialogBtnRemoveMemoryImage = v.findViewById(R.id.btnRemoveMemoryImage);

        if (e.watchDate != null) {
            dialogEdtWatchDate.setText(formatDate(e.watchDate));
        }

        if (e.rating != null && e.rating > 0) {
            dialogEdtRating.setText(String.valueOf(e.rating));
        }

        if (e.comment != null) {
            dialogEdtCommentHistory.setText(e.comment);
        }

        if (currentMemoryImageUrl != null && !currentMemoryImageUrl.trim().isEmpty()) {
            pintarPreviewMemoria(currentMemoryImageUrl);
        } else {
            limpiarPreviewMemoria();
        }

        dialogEdtWatchDate.setOnClickListener(view -> pickDate(dialogEdtWatchDate));

        dialogBtnPickMemoryImage.setOnClickListener(view -> pickMemoryImageLauncher.launch("image/*"));

        dialogBtnRemoveMemoryImage.setOnClickListener(view -> {
            selectedMemoryImageUri = null;
            currentMemoryImageUrl = "";
            limpiarPreviewMemoria();
        });

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(e.titulo != null ? e.titulo : "Historial")
                .setView(v)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    try {
                        String dateTxt = dialogEdtWatchDate.getText() != null
                                ? dialogEdtWatchDate.getText().toString().trim()
                                : "";

                        String ratingTxt = dialogEdtRating.getText() != null
                                ? dialogEdtRating.getText().toString().trim()
                                : "";

                        String commentTxt = dialogEdtCommentHistory.getText() != null
                                ? dialogEdtCommentHistory.getText().toString().trim()
                                : "";

                        Timestamp watchDate = dateTxt.isEmpty() ? null : parseDateStart(dateTxt);
                        Double rating = ratingTxt.isEmpty() ? 0.0 : Double.parseDouble(ratingTxt);

                        if (rating < 0 || rating > 10) {
                            mostrarError("La puntuación debe estar entre 0 y 10.");
                            return;
                        }

                        if (selectedMemoryImageUri != null) {
                            subirImagenMemoriaYGuardar(
                                    seguimientoSeleccionado,
                                    rating,
                                    watchDate,
                                    commentTxt
                            );
                        } else {
                            vm.updateHistorial(
                                    e.docId,
                                    rating,
                                    watchDate,
                                    commentTxt,
                                    currentMemoryImageUrl,
                                    () -> { },
                                    msg -> {
                                        if (getContext() != null) {
                                            Toast.makeText(getContext(), "Error: " + msg, Toast.LENGTH_SHORT).show();
                                        }
                                    }
                            );
                        }

                    } catch (Exception ex) {
                        mostrarError("Revisa los datos introducidos.");
                    }
                })
                .setNeutralButton("Progreso", (dialog, which) -> mostrarDialogoProgreso(e))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void subirImagenMemoriaYGuardar(SeguimientoFirestore e,
                                            Double rating,
                                            Timestamp watchDate,
                                            String commentTxt) {
        if (selectedMemoryImageUri == null) {
            return;
        }

        String extension = "jpg";
        String path = "memory_images/" + e.docId + "_" + System.currentTimeMillis() + "." + extension;

        StorageReference ref = FirebaseStorage.getInstance()
                .getReference()
                .child(path);

        ref.putFile(selectedMemoryImageUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null) {
                        throw task.getException();
                    }
                    return ref.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> {
                    String downloadUrl = uri.toString();
                    currentMemoryImageUrl = downloadUrl;

                    vm.updateHistorial(
                            e.docId,
                            rating,
                            watchDate,
                            commentTxt,
                            downloadUrl,
                            () -> {
                                if (getContext() != null) {
                                    Toast.makeText(getContext(), "Historial actualizado", Toast.LENGTH_SHORT).show();
                                }
                            },
                            msg -> {
                                if (getContext() != null) {
                                    Toast.makeText(getContext(), "Error: " + msg, Toast.LENGTH_SHORT).show();
                                }
                            }
                    );
                })
                .addOnFailureListener(err -> {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Error subiendo imagen: " + err.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void pintarPreviewMemoria(String source) {
        if (dialogImgMemoryPreview == null || dialogEmptyMemoryState == null || getContext() == null) return;

        dialogImgMemoryPreview.setVisibility(View.VISIBLE);
        dialogEmptyMemoryState.setVisibility(View.GONE);

        Glide.with(requireContext())
                .load(source)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(dialogImgMemoryPreview);
    }

    private void limpiarPreviewMemoria() {
        if (dialogImgMemoryPreview == null || dialogEmptyMemoryState == null) return;

        dialogImgMemoryPreview.setVisibility(View.GONE);
        dialogEmptyMemoryState.setVisibility(View.VISIBLE);
        dialogImgMemoryPreview.setImageDrawable(null);
    }

    private void mostrarDialogoFiltros() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialogo_filtros_seguimiento, null);

        AutoCompleteTextView spOrden = dialogView.findViewById(R.id.spOrdenSeguimiento);
        EditText edtFechaDesde = dialogView.findViewById(R.id.edtFechaDesde);
        EditText edtFechaHasta = dialogView.findViewById(R.id.edtFechaHasta);
        EditText edtRatingMin = dialogView.findViewById(R.id.edtRatingMin);
        EditText edtRatingMax = dialogView.findViewById(R.id.edtRatingMax);

        String[] ordenes = {
                "Fecha más reciente",
                "Fecha más antigua",
                "Puntuación mayor a menor",
                "Puntuación menor a mayor"
        };

        ArrayAdapter<String> adapterOrden = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                ordenes
        );
        spOrden.setAdapter(adapterOrden);

        SeguimientoFiltro actual = vm.getFiltroActual();

        if ("rating".equals(actual.orderBy)) {
            spOrden.setText(actual.ascending ? ordenes[3] : ordenes[2], false);
        } else {
            spOrden.setText(actual.ascending ? ordenes[1] : ordenes[0], false);
        }

        if (actual.fechaDesde != null) {
            edtFechaDesde.setText(formatDate(actual.fechaDesde));
        }
        if (actual.fechaHasta != null) {
            edtFechaHasta.setText(formatDate(actual.fechaHasta));
        }
        if (actual.ratingMin != null) {
            edtRatingMin.setText(String.valueOf(actual.ratingMin));
        }
        if (actual.ratingMax != null) {
            edtRatingMax.setText(String.valueOf(actual.ratingMax));
        }

        edtFechaDesde.setOnClickListener(v -> pickDate(edtFechaDesde));
        edtFechaHasta.setOnClickListener(v -> pickDate(edtFechaHasta));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Filtros avanzados")
                .setView(dialogView)
                .setPositiveButton("Aplicar", (dialog, which) -> {
                    try {
                        SeguimientoFiltro filtro = vm.getFiltroActual();

                        String seleccionOrden = spOrden.getText() != null
                                ? spOrden.getText().toString().trim()
                                : "";

                        switch (seleccionOrden) {
                            case "Fecha más antigua":
                                filtro.orderBy = "updatedAt";
                                filtro.ascending = true;
                                break;
                            case "Puntuación mayor a menor":
                                filtro.orderBy = "rating";
                                filtro.ascending = false;
                                break;
                            case "Puntuación menor a mayor":
                                filtro.orderBy = "rating";
                                filtro.ascending = true;
                                break;
                            case "Fecha más reciente":
                            default:
                                filtro.orderBy = "updatedAt";
                                filtro.ascending = false;
                                break;
                        }

                        String fechaDesdeTxt = edtFechaDesde.getText() != null
                                ? edtFechaDesde.getText().toString().trim()
                                : "";
                        String fechaHastaTxt = edtFechaHasta.getText() != null
                                ? edtFechaHasta.getText().toString().trim()
                                : "";
                        String ratingMinTxt = edtRatingMin.getText() != null
                                ? edtRatingMin.getText().toString().trim()
                                : "";
                        String ratingMaxTxt = edtRatingMax.getText() != null
                                ? edtRatingMax.getText().toString().trim()
                                : "";

                        filtro.fechaDesde = fechaDesdeTxt.isEmpty() ? null : parseDateStart(fechaDesdeTxt);
                        filtro.fechaHasta = fechaHastaTxt.isEmpty() ? null : parseDateEnd(fechaHastaTxt);

                        filtro.ratingMin = ratingMinTxt.isEmpty() ? null : Double.parseDouble(ratingMinTxt);
                        filtro.ratingMax = ratingMaxTxt.isEmpty() ? null : Double.parseDouble(ratingMaxTxt);

                        if (filtro.ratingMin != null && filtro.ratingMax != null
                                && filtro.ratingMin > filtro.ratingMax) {
                            mostrarError("La puntuación mínima no puede ser mayor que la máxima.");
                            return;
                        }

                        if (filtro.fechaDesde != null && filtro.fechaHasta != null
                                && filtro.fechaDesde.toDate().after(filtro.fechaHasta.toDate())) {
                            mostrarError("La fecha desde no puede ser posterior a la fecha hasta.");
                            return;
                        }

                        vm.setFiltro(filtro);

                    } catch (Exception e) {
                        mostrarError("Revisa los filtros introducidos.");
                    }
                })
                .setNeutralButton("Limpiar", (dialog, which) -> {
                    SeguimientoFiltro limpio = new SeguimientoFiltro();
                    limpio.texto = edtBuscar.getText() != null
                            ? edtBuscar.getText().toString().trim()
                            : "";
                    vm.setFiltro(limpio);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarError(String msg) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Filtro no válido")
                .setMessage(msg)
                .setPositiveButton("Aceptar", null)
                .show();
    }

    private void pickDate(EditText target) {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    String txt = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            dayOfMonth
                    );
                    target.setText(txt);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private String formatDate(Timestamp ts) {
        Calendar c = Calendar.getInstance();
        c.setTime(ts.toDate());
        return String.format(
                Locale.getDefault(),
                "%04d-%02d-%02d",
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH) + 1,
                c.get(Calendar.DAY_OF_MONTH)
        );
    }

    private Timestamp parseDateStart(String yyyyMMdd) {
        String[] p = yyyyMMdd.split("-");
        Calendar c = Calendar.getInstance();
        c.set(Calendar.YEAR, Integer.parseInt(p[0]));
        c.set(Calendar.MONTH, Integer.parseInt(p[1]) - 1);
        c.set(Calendar.DAY_OF_MONTH, Integer.parseInt(p[2]));
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return new Timestamp(c.getTime());
    }

    private Timestamp parseDateEnd(String yyyyMMdd) {
        String[] p = yyyyMMdd.split("-");
        Calendar c = Calendar.getInstance();
        c.set(Calendar.YEAR, Integer.parseInt(p[0]));
        c.set(Calendar.MONTH, Integer.parseInt(p[1]) - 1);
        c.set(Calendar.DAY_OF_MONTH, Integer.parseInt(p[2]));
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        c.set(Calendar.MILLISECOND, 999);
        return new Timestamp(c.getTime());
    }
}
package com.example.tmdbapp.ui.detalle;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tmdbapp.R;
import com.example.tmdbapp.data.repositorio.SeguimientoFirestoreRepositorio;
import com.example.tmdbapp.data.repositorio.UsersRepositorio;
import com.example.tmdbapp.model.MediaDetalle;
import com.example.tmdbapp.ui.list.adaptador.CastAdaptador;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Locale;

public class DetalleFragment extends Fragment {

    private DetalleViewModel vm;
    private CommentsViewModel commentsVm;
    private UsersRepositorio usersRepo;
    private SeguimientoFirestoreRepositorio seguimientoRepo;

    private RecyclerView rvCast;
    private TextView txtCastTitle;
    private CastAdaptador castAdaptador;

    private RecyclerView rvComments;
    private TextInputEditText edtComment;
    private MaterialButton btnSendComment;
    private CommentsAdapter commentsAdapter;

    private ImageView imgBackdrop, imgPoster;
    private TextView txtTitulo, txtGenres, txtOverview, txtQuickInfo;
    private ProgressBar progress;

    private Chip chipYear, chipRating, chipLang, chipRuntimeSeasons;
    private ExtendedFloatingActionButton fabTrailer;
    private MaterialButton btnTmdb;
    private MaterialButton btnRecomendaciones;

    private FloatingActionButton btnSeguimiento;

    private boolean enSeguimiento = false;
    private MediaDetalle detalleActual = null;

    private String tipo;
    private int id;
    private String ultimoTrailerKey = null;
    private String currentUserName = "";
    private String currentUid = null;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_detalle, container, false);

        imgBackdrop = v.findViewById(R.id.imgBackdrop);
        imgPoster = v.findViewById(R.id.imgPosterDetalle);
        txtTitulo = v.findViewById(R.id.txtTituloDetalle);
        txtGenres = v.findViewById(R.id.txtGenres);
        txtOverview = v.findViewById(R.id.txtOverviewDetalle);
        txtQuickInfo = v.findViewById(R.id.txtQuickInfo);
        progress = v.findViewById(R.id.progressDetalle);

        chipYear = v.findViewById(R.id.chipYearDetalle);
        chipRating = v.findViewById(R.id.chipRatingDetalle);
        chipLang = v.findViewById(R.id.chipLangDetalle);
        chipRuntimeSeasons = v.findViewById(R.id.chipRuntimeSeasons);

        fabTrailer = v.findViewById(R.id.fabTrailer);
        btnTmdb = v.findViewById(R.id.btnTmdb);
        btnRecomendaciones = v.findViewById(R.id.btnRecomendaciones);

        txtCastTitle = v.findViewById(R.id.txtCastTitle);
        rvCast = v.findViewById(R.id.recyclerCast);

        edtComment = v.findViewById(R.id.edtComment);
        btnSendComment = v.findViewById(R.id.btnSendComment);
        rvComments = v.findViewById(R.id.recyclerComments);

        castAdaptador = new CastAdaptador();
        rvCast.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvCast.setAdapter(castAdaptador);

        commentsAdapter = new CommentsAdapter();
        rvComments.setLayoutManager(new LinearLayoutManager(getContext()));
        rvComments.setNestedScrollingEnabled(false);
        rvComments.setAdapter(commentsAdapter);

        txtCastTitle.setVisibility(View.GONE);
        rvCast.setVisibility(View.GONE);

        setFabEnabled(false);

        btnSeguimiento = v.findViewById(R.id.btnSeguimiento);

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        Bundle args = getArguments();
        if (args == null) {
            Toast.makeText(getContext(), "Sin datos de navegación", Toast.LENGTH_SHORT).show();
            return v;
        }

        tipo = args.getString("mediaType", "movie");
        id = args.getInt("id", -1);

        vm = new ViewModelProvider(this).get(DetalleViewModel.class);
        commentsVm = new ViewModelProvider(this).get(CommentsViewModel.class);
        usersRepo = new UsersRepositorio();
        seguimientoRepo = new SeguimientoFirestoreRepositorio();

        vm.getDetalle().observe(getViewLifecycleOwner(), res -> {
            switch (res.estado) {
                case CARGANDO:
                    progress.setVisibility(View.VISIBLE);
                    break;

                case EXITO:
                    progress.setVisibility(View.GONE);
                    if (res.datos != null) {
                        detalleActual = res.datos;
                        pintarDetalle(res.datos);
                        cargarEstadoSeguimiento();
                    }
                    break;

                case ERROR:
                    progress.setVisibility(View.GONE);
                    Toast.makeText(getContext(), res.mensaje, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        vm.getTrailerKey().observe(getViewLifecycleOwner(), res -> {
            if (res.estado == com.example.tmdbapp.util.recurso.Estado.EXITO) {
                ultimoTrailerKey = res.datos;
                setFabEnabled(ultimoTrailerKey != null && !ultimoTrailerKey.isEmpty());
            }
        });

        vm.getCast().observe(getViewLifecycleOwner(), res -> {
            switch (res.estado) {
                case CARGANDO:
                    break;

                case EXITO:
                    if (res.datos != null && !res.datos.isEmpty()) {
                        txtCastTitle.setVisibility(View.VISIBLE);
                        rvCast.setVisibility(View.VISIBLE);
                        castAdaptador.submit(res.datos);
                    } else {
                        txtCastTitle.setVisibility(View.GONE);
                        rvCast.setVisibility(View.GONE);
                    }
                    break;

                case ERROR:
                    txtCastTitle.setVisibility(View.GONE);
                    rvCast.setVisibility(View.GONE);
                    break;
            }
        });

        usersRepo.observeDisplayName().observe(getViewLifecycleOwner(), name -> {
            currentUserName = name != null ? name.trim() : "";
        });

        commentsVm.observe(tipo, id).observe(getViewLifecycleOwner(), list -> {
            commentsAdapter.submit(list);
        });

        vm.cargarDetalle(tipo, id);
        vm.cargarTrailer(tipo, id);
        vm.cargarCast(tipo, id);

        fabTrailer.setOnClickListener(view -> abrirTrailer());
        btnTmdb.setOnClickListener(view -> abrirTmdb());

        if (btnRecomendaciones != null) {
            btnRecomendaciones.setOnClickListener(view -> abrirRecomendaciones());
        }

        if (btnSeguimiento != null) {
            btnSeguimiento.setOnClickListener(view -> toggleSeguimiento());
        }

        btnSendComment.setOnClickListener(view -> enviarComentario());

        return v;
    }

    private void enviarComentario() {
        String msg = edtComment.getText() != null ? edtComment.getText().toString().trim() : "";

        if (TextUtils.isEmpty(msg)) {
            Toast.makeText(getContext(), "Escribe un comentario", Toast.LENGTH_SHORT).show();
            return;
        }

        String userNameToSend = !TextUtils.isEmpty(currentUserName) ? currentUserName : "Usuario";

        commentsVm.send(tipo, id, userNameToSend, msg,
                () -> {
                    if (edtComment != null) edtComment.setText("");
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Comentario enviado", Toast.LENGTH_SHORT).show();
                    }
                },
                err -> {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Error: " + err, Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void pintarDetalle(MediaDetalle d) {
        txtTitulo.setText(d.getTituloVisible());

        String genres = d.getGenresText();
        txtGenres.setText(genres != null ? genres : "—");

        txtOverview.setText((d.overview != null && !d.overview.isEmpty())
                ? d.overview
                : "Sin sinopsis disponible.");

        String backdropUrl = d.getBackdropUrl();
        String posterUrl = d.getPosterUrl();

        Glide.with(requireContext())
                .load(backdropUrl != null ? backdropUrl : posterUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .into(imgBackdrop);

        Glide.with(requireContext())
                .load(posterUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .into(imgPoster);

        setChipTextOrHide(chipYear, d.getYear());

        String rating = (d.vote_average > 0)
                ? "★ " + String.format(Locale.US, "%.1f", d.vote_average)
                : null;
        setChipTextOrHide(chipRating, rating);

        String lang = d.getLanguageUpper();
        setChipTextOrHide(chipLang, lang);

        String rt = null;
        if ("movie".equals(tipo) && d.runtime > 0) rt = d.runtime + " min";
        if ("tv".equals(tipo) && d.number_of_seasons > 0) rt = d.number_of_seasons + " temporadas";
        setChipTextOrHide(chipRuntimeSeasons, rt);

        txtQuickInfo.setText(buildQuickInfo(d));
    }

    private String buildQuickInfo(MediaDetalle d) {
        StringBuilder sb = new StringBuilder();

        if (d.vote_count > 0) sb.append("Votos: ").append(d.vote_count).append("\n");
        if (d.popularity > 0) sb.append("Popularidad: ").append(String.format(Locale.US, "%.0f", d.popularity)).append("\n");

        if ("movie".equals(tipo) && d.runtime > 0) sb.append("Duración: ").append(d.runtime).append(" min\n");
        if ("tv".equals(tipo) && d.number_of_seasons > 0) sb.append("Temporadas: ").append(d.number_of_seasons).append("\n");

        if (d.original_language != null && !d.original_language.isEmpty()) {
            sb.append("Idioma original: ").append(d.original_language.toUpperCase(Locale.ROOT)).append("\n");
        }

        if (d.release_date != null && !d.release_date.isEmpty()) sb.append("Estreno: ").append(d.release_date).append("\n");
        if (d.first_air_date != null && !d.first_air_date.isEmpty()) sb.append("Primera emisión: ").append(d.first_air_date).append("\n");

        String g = d.getGenresText();
        if (g != null) sb.append("Géneros: ").append(g).append("\n");

        if (sb.length() == 0) return "Información adicional no disponible.";
        return sb.toString().trim();
    }

    private void setChipTextOrHide(Chip chip, String text) {
        if (text == null || text.trim().isEmpty()) {
            chip.setVisibility(View.GONE);
        } else {
            chip.setVisibility(View.VISIBLE);
            chip.setText(text);
            chip.setClickable(false);
            chip.setFocusable(false);
        }
    }

    private void setFabEnabled(boolean enabled) {
        fabTrailer.setEnabled(enabled);
        fabTrailer.setAlpha(enabled ? 1f : 0.45f);
    }

    private void abrirTrailer() {
        if (ultimoTrailerKey == null || ultimoTrailerKey.isEmpty()) {
            Toast.makeText(getContext(), "No hay tráiler disponible", Toast.LENGTH_SHORT).show();
            return;
        }

        String webUrl = "https://www.youtube.com/watch?v=" + ultimoTrailerKey;

        Intent appIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:" + ultimoTrailerKey));
        appIntent.setPackage("com.google.android.youtube");

        Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl));

        try {
            startActivity(appIntent);
        } catch (ActivityNotFoundException e) {
            startActivity(webIntent);
        }
    }

    private void abrirTmdb() {
        String url = "https://www.themoviedb.org/" + ("movie".equals(tipo) ? "movie" : "tv") + "/" + id;
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private void abrirRecomendaciones() {
        Bundle b = new Bundle();
        b.putInt("id", id);
        b.putString("mediaType", tipo);

        NavHostFragment.findNavController(this)
                .navigate(R.id.action_detalleFragment_to_recomendacionesFragment, b);
    }

    private void cargarEstadoSeguimiento() {
        if (btnSeguimiento == null) return;

        if (currentUid == null || currentUid.trim().isEmpty()) {
            enSeguimiento = false;
            btnSeguimiento.setImageResource(android.R.drawable.ic_menu_recent_history);
            return;
        }

        btnSeguimiento.setImageResource(
                enSeguimiento
                        ? android.R.drawable.checkbox_on_background
                        : android.R.drawable.ic_menu_recent_history
        );
    }

    private void toggleSeguimiento() {
        if (btnSeguimiento == null) return;

        if (currentUid == null || currentUid.trim().isEmpty()) {
            Toast.makeText(getContext(), "Debes iniciar sesión", Toast.LENGTH_SHORT).show();
            return;
        }

        if (detalleActual == null) {
            Toast.makeText(getContext(), "Aún cargando detalle…", Toast.LENGTH_SHORT).show();
            return;
        }

        seguimientoRepo.toggle(
                tipo,
                id,
                detalleActual.getTituloVisible(),
                detalleActual.poster_path,
                new SeguimientoFirestoreRepositorio.ToggleCallback() {
                    @Override
                    public void onResult(boolean added) {
                        if (!isAdded()) return;

                        enSeguimiento = added;

                        requireActivity().runOnUiThread(() -> {
                            btnSeguimiento.setImageResource(
                                    added
                                            ? android.R.drawable.checkbox_on_background
                                            : android.R.drawable.ic_menu_recent_history
                            );

                            Toast.makeText(
                                    getContext(),
                                    added ? "Añadido a Seguimiento" : "Quitado de Seguimiento",
                                    Toast.LENGTH_SHORT
                            ).show();
                        });
                    }

                    @Override
                    public void onError(String msg) {
                        if (!isAdded()) return;

                        requireActivity().runOnUiThread(() ->
                                Toast.makeText(getContext(), "Error: " + msg, Toast.LENGTH_SHORT).show()
                        );
                    }
                }
        );
    }
}
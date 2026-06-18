package com.example.tmdbapp.ui.recomendaciones;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tmdbapp.R;
import com.example.tmdbapp.model.MediaItem;

public class RecomendacionesFragment extends Fragment {

    private RecomendacionesViewModel vm;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_recomendaciones, container, false);

        RecyclerView rv = v.findViewById(R.id.recyclerRecomendaciones);  //Lista
        TextView txtEmpty = v.findViewById(R.id.txtEmptyRecomendaciones);  //TextView
        ProgressBar progress = v.findViewById(R.id.progressRecomendaciones);  //ProgressBar

        //RecyclerView
        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        RecomendacionesAdaptador adapter = new RecomendacionesAdaptador(this::abrirDetalle);
        rv.setAdapter(adapter);



        vm = new ViewModelProvider(this).get(RecomendacionesViewModel.class);

        Bundle args = getArguments();
        String mediaType = args != null ? args.getString("mediaType", "movie") : "movie";
        int tmdbId = args != null ? args.getInt("id", -1) : -1;

        vm.getRecomendaciones().observe(getViewLifecycleOwner(), res -> {
            switch (res.estado) {
                case CARGANDO:
                    progress.setVisibility(View.VISIBLE);  //Progress
                    txtEmpty.setVisibility(View.GONE);
                    break;

                case EXITO:
                    progress.setVisibility(View.GONE);
                    adapter.submit(res.datos);

                    boolean vacio = (res.datos == null || res.datos.isEmpty());
                    txtEmpty.setVisibility(vacio ? View.VISIBLE : View.GONE);
                    if (vacio) {
                        txtEmpty.setText("No hay recomendaciones disponibles");
                    }
                    break;

                case ERROR:
                    progress.setVisibility(View.GONE);
                    txtEmpty.setVisibility(View.VISIBLE);
                    txtEmpty.setText(
                            res.mensaje != null
                                    ? res.mensaje
                                    : "No se pudieron cargar las recomendaciones"
                    );
                    break;
            }
        });

        if (tmdbId != -1) {
            vm.cargar(mediaType, tmdbId);  // Carga recomendaciones
        } else {
            txtEmpty.setVisibility(View.VISIBLE);
            txtEmpty.setText("Contenido no válido");
        }

        return v;
    }

    private void abrirDetalle(MediaItem item) {
        Bundle b = new Bundle();
        b.putInt("id", item.id);
        b.putString("mediaType", item.name != null && item.title == null ? "tv" : "movie");

        NavHostFragment.findNavController(this)
                .navigate(R.id.detalleFragment, b);
    }
}
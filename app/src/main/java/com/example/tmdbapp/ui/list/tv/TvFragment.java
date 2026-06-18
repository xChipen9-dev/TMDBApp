package com.example.tmdbapp.ui.list.tv;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.tmdbapp.R;
import com.example.tmdbapp.data.repositorio.PendientesFirestoreRepositorio;
import com.example.tmdbapp.ui.list.adaptador.MediaAdaptador;
import com.facebook.shimmer.ShimmerFrameLayout;

public class TvFragment extends Fragment {

    private TvViewModel vm;
    private SwipeRefreshLayout swipe;
    private MediaAdaptador adaptador;
    private RecyclerView rv;
    private TextView empty;
    private ShimmerFrameLayout shimmer;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_tv, container, false);

        swipe = v.findViewById(R.id.swipeTv);
        rv = v.findViewById(R.id.recyclerTv);
        empty = v.findViewById(R.id.txtEmptyTv);
        shimmer = v.findViewById(R.id.shimmerTv);

        PendientesFirestoreRepositorio repoPendientes = new PendientesFirestoreRepositorio();

        adaptador = new MediaAdaptador(
                item -> {
                    Bundle b = new Bundle();
                    b.putString("mediaType", "tv");
                    b.putInt("id", item.id);
                    Navigation.findNavController(v).navigate(R.id.action_listFragment_to_detalleFragment, b);
                },
                item -> {
                    repoPendientes.toggle("tv", item, new PendientesFirestoreRepositorio.ToggleCallback() {
                        @Override
                        public void onResult(boolean added) {
                            if (!isAdded()) return;

                            requireActivity().runOnUiThread(() ->
                                    Toast.makeText(
                                            getContext(),
                                            added ? "✅ Añadido a pendientes" : "🗑️ Quitado de pendientes",
                                            Toast.LENGTH_SHORT
                                    ).show()
                            );
                        }

                        @Override
                        public void onError(String msg) {
                            if (!isAdded()) return;

                            requireActivity().runOnUiThread(() ->
                                    Toast.makeText(getContext(), "Error: " + msg, Toast.LENGTH_SHORT).show()
                            );
                        }
                    });
                }
        );

        rv.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rv.setAdapter(adaptador);

        vm = new ViewModelProvider(this).get(TvViewModel.class);

        vm.getEstado().observe(getViewLifecycleOwner(), res -> {
            switch (res.estado) {
                case CARGANDO:
                    swipe.setRefreshing(true);

                    shimmer.setVisibility(View.VISIBLE);
                    shimmer.startShimmer();
                    empty.setVisibility(View.GONE);
                    break;

                case EXITO:
                    swipe.setRefreshing(false);

                    shimmer.stopShimmer();
                    shimmer.setVisibility(View.GONE);

                    boolean isEmpty = (res.datos == null || res.datos.isEmpty());
                    empty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);

                    adaptador.submit(res.datos);
                    rv.scheduleLayoutAnimation();
                    break;

                case ERROR:
                    swipe.setRefreshing(false);

                    shimmer.stopShimmer();
                    shimmer.setVisibility(View.GONE);

                    empty.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Error: " + res.mensaje, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        vm.cargarPrimera();
        swipe.setOnRefreshListener(() -> vm.cargarSiguiente());
        swipe.setColorSchemeResources(R.color.md_primary, R.color.md_secondary);

        return v;
    }
}
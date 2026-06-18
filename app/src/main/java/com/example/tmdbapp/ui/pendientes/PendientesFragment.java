package com.example.tmdbapp.ui.pendientes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tmdbapp.R;
import com.example.tmdbapp.model.PendientesFirestore;
import com.google.android.material.button.MaterialButton;

public class PendientesFragment extends Fragment {

    private PendientesViewModel vm;
    private PendientesFirestoreAdaptador adaptador;

    private RecyclerView rv;
    private View emptyContainer;
    private MaterialButton btnExplorar;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_pendientes, container, false);

        rv = v.findViewById(R.id.recyclerPendientes);
        emptyContainer = v.findViewById(R.id.emptyContainer);
        btnExplorar = v.findViewById(R.id.btnExplorar);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        vm = new ViewModelProvider(this).get(PendientesViewModel.class);

        adaptador = new PendientesFirestoreAdaptador(new PendientesFirestoreAdaptador.OnClick() {
            @Override
            public void onOpen(PendientesFirestore e) {
                Bundle b = new Bundle();
                b.putString("mediaType", e.mediaType);
                b.putInt("id", e.tmdbId);

                NavHostFragment.findNavController(PendientesFragment.this)
                        .navigate(R.id.action_pendientes_to_detalle, b);
            }

            @Override
            public void onRemove(PendientesFirestore e) {
                vm.remove(e.mediaType, e.tmdbId,
                        () -> {
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "🗑️ Quitado de pendientes", Toast.LENGTH_SHORT).show();
                            }
                        },
                        err -> {
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Error: " + err, Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        rv.setAdapter(adaptador);

        vm.getPendientes().observe(getViewLifecycleOwner(), list -> {
            adaptador.submit(list);

            boolean isEmpty = (list == null || list.isEmpty());

            if (emptyContainer != null) {
                emptyContainer.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            }
            rv.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        if (btnExplorar != null) {
            btnExplorar.setOnClickListener(view ->
                    NavHostFragment.findNavController(PendientesFragment.this)
                            .navigate(R.id.listFragment)
            );
        }

        return v;
    }
}
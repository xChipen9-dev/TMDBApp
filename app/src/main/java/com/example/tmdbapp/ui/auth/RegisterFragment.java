package com.example.tmdbapp.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.tmdbapp.R;
import com.example.tmdbapp.data.repositorio.UsersRepositorio;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class RegisterFragment extends Fragment {

    private FirebaseAuth auth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_register, container, false);

        auth = FirebaseAuth.getInstance();

        TextInputEditText edtEmail = v.findViewById(R.id.edtEmail);
        TextInputEditText edtPass  = v.findViewById(R.id.edtPass);
        TextInputEditText edtPass2 = v.findViewById(R.id.edtPass2);

        MaterialButton btnRegister = v.findViewById(R.id.btnRegister);
        MaterialButton btnGoogle   = v.findViewById(R.id.btnGoogle);

        TextView btnGoLogin = v.findViewById(R.id.btnGoLogin);

        btnGoLogin.setOnClickListener(view ->
                NavHostFragment.findNavController(this).navigate(R.id.action_register_to_login)
        );

        btnRegister.setOnClickListener(view -> {
            String email = edtEmail.getText() != null ? edtEmail.getText().toString().trim() : "";
            String pass  = edtPass.getText()  != null ? edtPass.getText().toString() : "";
            String pass2 = edtPass2.getText() != null ? edtPass2.getText().toString() : "";

            if (!isValidEmail(email)) {
                toast("Email no válido (debe tener @ y un dominio con punto).");
                return;
            }
            if (!isValidPassword(pass)) {
                toast("La contraseña debe tener mínimo 8 caracteres, al menos 1 letra y 1 número.");
                return;
            }
            if (!pass.equals(pass2)) {
                toast("Las contraseñas no coinciden.");
                return;
            }

            btnRegister.setEnabled(false);

            auth.createUserWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(r -> {


                        auth.signOut();

                        toast("Cuenta creada. Ahora inicia sesión.");

                        NavHostFragment.findNavController(this)
                                .navigate(R.id.action_register_to_login);
                    })
                    .addOnFailureListener(e -> toast("Error registro: " + e.getMessage()))
                    .addOnCompleteListener(task -> btnRegister.setEnabled(true));
        });

        btnGoogle.setOnClickListener(view -> {

            if (requireActivity() instanceof AuthActivity) {
                ((AuthActivity) requireActivity()).startGoogleLogin();
            } else {
                toast("AuthActivity no disponible");
            }
        });

        return v;
    }

    private boolean isValidEmail(String email) {

        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isValidPassword(String pass) {
        if (pass == null) return false;
        if (pass.length() < 8) return false;

        boolean hasLetter = pass.matches(".*[A-Za-z].*");
        boolean hasNumber = pass.matches(".*\\d.*");
        return hasLetter && hasNumber;
    }

    private void toast(String msg) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
    }
}
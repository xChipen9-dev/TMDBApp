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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class LoginFragment extends Fragment {

    private FirebaseAuth auth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_login, container, false);

        auth = FirebaseAuth.getInstance();

        TextInputEditText edtEmail = v.findViewById(R.id.edtEmail);
        TextInputEditText edtPass  = v.findViewById(R.id.edtPass);

        MaterialButton btnLogin = v.findViewById(R.id.btnLogin);
        MaterialButton btnGoogle = v.findViewById(R.id.btnGoogle);

        TextView btnReset = v.findViewById(R.id.btnReset);
        TextView btnGoRegister = v.findViewById(R.id.btnGoRegister);

        btnGoRegister.setOnClickListener(view ->
                NavHostFragment.findNavController(this).navigate(R.id.action_login_to_register)
        );

        btnLogin.setOnClickListener(view -> {
            String email = edtEmail.getText() != null ? edtEmail.getText().toString().trim() : "";
            String pass  = edtPass.getText()  != null ? edtPass.getText().toString() : "";

            if (!isValidEmail(email)) {
                toast("Email no válido");
                return;
            }
            if (TextUtils.isEmpty(pass)) {
                toast("Introduce la contraseña");
                return;
            }

            auth.signInWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(r -> ((AuthActivity) requireActivity()).goMain())
                    .addOnFailureListener(e -> toast("Error login: " + e.getMessage()));
        });

        btnReset.setOnClickListener(view -> {
            String email = edtEmail.getText() != null ? edtEmail.getText().toString().trim() : "";
            if (!isValidEmail(email)) {
                toast("Escribe tu email para resetear la contraseña");
                return;
            }
            auth.sendPasswordResetEmail(email)
                    .addOnSuccessListener(r -> toast("Email de reseteo enviado"))
                    .addOnFailureListener(e -> toast("Error: " + e.getMessage()));
        });

        btnGoogle.setOnClickListener(view -> {
            if (requireActivity() instanceof AuthActivity) {
                ((AuthActivity) requireActivity()).startGoogleLogin();
            }
        });

        return v;
    }

    private boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private void toast(String msg) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
    }
}
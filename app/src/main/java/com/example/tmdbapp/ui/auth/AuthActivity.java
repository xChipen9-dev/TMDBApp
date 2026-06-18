package com.example.tmdbapp.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tmdbapp.R;
import com.example.tmdbapp.ui.main.MainActivity;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;

public class AuthActivity extends AppCompatActivity {

    public static final String EXTRA_FORCE_AUTH = "force_auth";

    private FirebaseAuth auth;
    private GoogleSignInClient googleClient;

    private final ActivityResultLauncher<Intent> googleLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                Intent data = result.getData();
                Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
                try {
                    GoogleSignInAccount acc = task.getResult(ApiException.class);
                    if (acc == null) {
                        Toast.makeText(this, "Google Sign-In cancelado", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    firebaseAuthWithGoogle(acc.getIdToken());
                } catch (ApiException e) {
                    Toast.makeText(this, "Error Google Sign-In: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();

        String webClientId = getString(R.string.default_web_client_id);
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build();
        googleClient = GoogleSignIn.getClient(this, gso);

        boolean forceAuth = getIntent() != null && getIntent().getBooleanExtra(EXTRA_FORCE_AUTH, false);
        if (!forceAuth && auth.getCurrentUser() != null) {
            goMain();
            return;
        }

        setContentView(R.layout.activity_auth);
    }

    public void startGoogleLogin() {
        if (googleClient == null) {
            Toast.makeText(this, "Google Sign-In no configurado", Toast.LENGTH_SHORT).show();
            return;
        }
        googleLauncher.launch(googleClient.getSignInIntent());
    }

    private void firebaseAuthWithGoogle(String idToken) {
        if (idToken == null) {
            Toast.makeText(this, "Falta ID Token (revisa default_web_client_id)", Toast.LENGTH_LONG).show();
            return;
        }
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(credential)
                .addOnSuccessListener(r -> goMain())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error Firebase Google: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    public void goMain() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
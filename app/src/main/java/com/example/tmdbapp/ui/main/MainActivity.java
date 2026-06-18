package com.example.tmdbapp.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.tmdbapp.R;

import com.example.tmdbapp.data.repositorio.UsersRepositorio;
import com.example.tmdbapp.data.settings.SettingsRepositorio;
import com.example.tmdbapp.ui.auth.AuthActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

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

    private NavController navController;
    private AppBarConfiguration appBarConfiguration;

    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {

        SettingsRepositorio settings = new SettingsRepositorio(this);
        AppCompatDelegate.setDefaultNightMode(
                settings.isDarkMode()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);


        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHost == null) {
            throw new IllegalStateException("NavHostFragment no encontrado. Revisa R.id.nav_host_fragment en activity_main.xml");
        }

        navController = navHost.getNavController();

        Set<Integer> topLevel = new HashSet<>();
        topLevel.add(R.id.listFragment);
        topLevel.add(R.id.pendientesFragment);
        topLevel.add(R.id.seguimientoFragment);

        appBarConfiguration = new AppBarConfiguration.Builder(topLevel).build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        NavigationUI.setupWithNavController(bottomNav, navController);

        ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (v, insets) -> {
            int bottomInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;

            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop(),
                    v.getPaddingRight(),
                    bottomInset
            );
            return insets;
        });


    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.top_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.action_settings) {
            navController.navigate(R.id.settingsFragment);
            return true;
        }

        if (item.getItemId() == R.id.action_auth) {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

            if (user == null) {
                Intent i = new Intent(this, AuthActivity.class);
                startActivity(i);
            } else {
                mostrarPanelCuenta(user);
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void mostrarPanelCuenta(FirebaseUser user) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.sheet_cuenta, null);
        dialog.setContentView(view);

        TextView txtNombre = view.findViewById(R.id.txtAccountName);
        TextView txtEmail = view.findViewById(R.id.txtAccountEmail);
        androidx.appcompat.widget.AppCompatImageView imgAvatar =
                view.findViewById(R.id.imgAccountAvatar);
        MaterialButton btnLogout = view.findViewById(R.id.btnAccountLogout);
        MaterialButton btnAjustes = view.findViewById(R.id.btnAccountSettings);

        String email = user.getEmail();
        if (email == null || email.trim().isEmpty()) {
            email = "Sin email";
        }
        txtEmail.setText(email);
        txtNombre.setText("Cargando...");

        UsersRepositorio usersRepo = new UsersRepositorio();

        usersRepo.observeDisplayName().observe(this, name -> {
            if (name != null && !name.trim().isEmpty()) {
                txtNombre.setText(name);
            } else {
                txtNombre.setText("Usuario");
            }
        });

        usersRepo.observeAvatar().observe(this, avatarName -> {
            int resId = getAvatarResId(avatarName);
            if (resId != 0) {
                imgAvatar.setImageResource(resId);
            } else {
                imgAvatar.setImageResource(R.drawable.avatar_default);
            }
        });

        imgAvatar.setOnClickListener(v -> mostrarSelectorAvatar(usersRepo));

        btnAjustes.setOnClickListener(v -> {
            dialog.dismiss();
            navController.navigate(R.id.settingsFragment);
        });

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            dialog.dismiss();

            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();

            Intent i = new Intent(this, AuthActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });

        dialog.show();
    }

    private void mostrarSelectorAvatar(UsersRepositorio usersRepo) {
        BottomSheetDialog avatarDialog = new BottomSheetDialog(this);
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
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Avatar actualizado", Toast.LENGTH_SHORT).show();
                            avatarDialog.dismiss();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
            });
        }

        avatarDialog.show();
    }

    private int getAvatarResId(String avatarName) {
        if (avatarName == null || avatarName.trim().isEmpty()) {
            return R.drawable.avatar_default;
        }

        int resId = getResources().getIdentifier(avatarName, "drawable", getPackageName());
        return resId != 0 ? resId : R.drawable.avatar_default;
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
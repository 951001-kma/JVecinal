package com.koma.jvecinal.models;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.koma.jvecinal.R;
import com.koma.jvecinal.database.DatabaseHelper;

import androidx.appcompat.widget.Toolbar;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavController navController;
    private AppBarConfiguration appBarConfiguration;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();
        DatabaseHelper.getInstance(this).initializeDatabase();
        setupNavigation();
    }

    private void setupNavigation() {
        // Inicializar vistas
        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbar);
        navigationView = findViewById(R.id.navigationView);

        // Configurar Toolbar
        setSupportActionBar(toolbar);

        // Configurar Navigation Component
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        navController = navHost.getNavController();

        // Configurar AppBarConfiguration - SOLO los fragments que deben mostrar el drawer
        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.dataFragment,      // DataFragment muestra drawer
                R.id.acercaFragment,    // AcercaFragment muestra drawer
                R.id.insertFragment,    // InsertFragment muestra drawer
                R.id.managmentFragment, // ManagmentFragment muestra drawer
                R.id.paymentFragment,   // PaymentFragment muestra drawer
                R.id.reportFragment     // ReportFragment muestra drawer
        )
                .setOpenableLayout(drawerLayout)
                .build();

        // Configurar Action Bar con Navigation - ESTO CREA EL HAMBURGER ICON
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        // Configurar NavigationView
        setupNavigationView();

        // Observar cambios de destino para controlar visibilidad del drawer
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int destinationId = destination.getId();

            if (destinationId == R.id.loginFragment) {
                // OCULTAR drawer y toolbar en login
                setDrawerEnabled(false);
                hideToolbar();
            } else {
                // MOSTRAR drawer y toolbar en todos los demás fragments
                setDrawerEnabled(true);
                showToolbar();

                // Actualizar título de la toolbar
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(destination.getLabel());
                }
            }
        });
    }

    private void setupNavigationView() {
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem menuItem) {
                int itemId = menuItem.getItemId();

                // Navegar directamente por ID del destino
                if (itemId == R.id.nav_data) {
                    navController.navigate(R.id.dataFragment);
                } else if (itemId == R.id.nav_insert) {
                    navController.navigate(R.id.insertFragment);
                } else if (itemId == R.id.nav_managment) {
                    navController.navigate(R.id.managmentFragment);
                } else if (itemId == R.id.nav_payment) {
                    navController.navigate(R.id.paymentFragment);
                } else if (itemId == R.id.nav_report) {
                    navController.navigate(R.id.reportFragment);
                }

                // Cerrar el drawer después de seleccionar
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
        });
    }

    // Método para habilitar/deshabilitar el drawer
    public void setDrawerEnabled(boolean enabled) {
        if (enabled) {
            // Habilitar drawer - mostrar hamburger icon
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        } else {
            // Deshabilitar drawer - ocultar hamburger icon
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            }
        }
    }

    private void showToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().show();
        }
    }

    private void hideToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Manejar el click en el hamburger icon
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }

    // Método para abrir el drawer manualmente (para testing)
    public void openDrawer() {
        if (drawerLayout != null) {
            drawerLayout.openDrawer(GravityCompat.START);
        }
    }
}
package com.koma.jvecinal.models;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import com.koma.jvecinal.R;
import com.koma.jvecinal.database.DatabaseHelper;

public class MainActivity extends AppCompatActivity {
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        DatabaseHelper.getInstance(this).initializeDatabase();

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_acerca) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new AcercaFragment()).commit();
            } else if (id == R.id.nav_insert) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new InsertFragment()).commit();
            } else if (id == R.id.nav_managment) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new ManagementFragment()).commit();
            } else if (id == R.id.nav_payment) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new PaymentFragment()).commit();
            } else if (id == R.id.nav_report) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new ReportFragment()).commit();
            }
            drawerLayout.closeDrawers();
            return true;
        });

        if (savedInstanceState == null) {
            navigationView.setCheckedItem(R.id.nav_acerca);
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new AcercaFragment()).commit();
        }
    }
}

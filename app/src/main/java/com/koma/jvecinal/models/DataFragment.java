package com.koma.jvecinal.models;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.google.firebase.auth.FirebaseAuth;
import com.koma.jvecinal.R;

public class DataFragment extends Fragment {

    private TextView textViewWelcome;
    private Button btnLogout, btnRegistrar, btnReportes;
    private FirebaseAuth auth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_data, container, false);

        // Inicializar vistas
        textViewWelcome = view.findViewById(R.id.textViewWelcome);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnRegistrar = view.findViewById(R.id.btnRegistrar);
        btnReportes = view.findViewById(R.id.btnReportes);

        // Inicializar Firebase Auth
        auth = FirebaseAuth.getInstance();

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // DEBUG: Verificar que estamos en DataFragment
        System.out.println("DEBUG: DataFragment - onViewCreated");

        // Mostrar email del usuario actual
        if (auth.getCurrentUser() != null) {
            String userEmail = auth.getCurrentUser().getEmail();
            textViewWelcome.setText("Bienvenido");
        } else {
            textViewWelcome.setText("Bienvenido al área principal");
        }

        // Configurar listeners
        setupClickListeners();

        // Forzar habilitación del drawer
        enableDrawer();
    }

    @Override
    public void onResume() {
        super.onResume();
        System.out.println("DEBUG: DataFragment - onResume");
        enableDrawer();
    }

    private void enableDrawer() {
        // Asegurar que el drawer está habilitado
        if (getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.setDrawerEnabled(true);
            System.out.println("DEBUG: Drawer habilitado desde DataFragment");
        } else {
            System.out.println("DEBUG: Activity no es MainActivity");
        }
    }

    private void setupClickListeners() {
        // Logout
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutUser();
            }
        });

        // Navegar a PaymentFragment (Registrar)
        btnRegistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_data_to_payment);
            }
        });

        // Navegar a ReportFragment (Reportes)
        btnReportes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_data_to_report);
            }
        });
    }

    private void logoutUser() {
        // Cerrar sesión en Firebase
        auth.signOut();

        // Navegar de vuelta al LoginFragment
        Navigation.findNavController(requireView())
                .navigate(R.id.action_dataFragment_to_loginFragment);
    }
}
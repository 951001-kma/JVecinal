package com.koma.jvecinal.models;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.koma.jvecinal.R;
import com.koma.jvecinal.database.UserDao;

import java.util.List;

public class ReportFragment extends Fragment {

    private Button btnViewAll;
    private TextView tvResult;
    private UserDao userDao;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inicializar vistas
        initViews(view);

        // Inicializar UserDao
        userDao = new UserDao(requireContext());

        // Configurar listeners
        setupListeners();
    }

    private void initViews(View view) {
        btnViewAll = view.findViewById(R.id.btnViewAll);
        tvResult = view.findViewById(R.id.tvResult);
    }


    private void setupListeners() {
        btnViewAll.setOnClickListener(v -> loadAllUsers());
    }

    private void loadAllUsers() {
        try {
            List<User> usuarios = userDao.getAllUsers();

            if (usuarios.isEmpty()) {
                tvResult.setText("No hay usuarios registrados");
                Toast.makeText(requireContext(), "No hay usuarios", Toast.LENGTH_SHORT).show();
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append("Total usuarios: ").append(usuarios.size()).append("\n\n");

                for (User user : usuarios) {
                    sb.append("• ").append(user.getName())
                            .append(" (DNI: ").append(user.getDni())
                            .append(") - ").append(user.getActive() == 1 ? "Activo" : "Inactivo")
                            .append("\n");
                }

                tvResult.setText(sb.toString());
                Toast.makeText(requireContext(), "Usuarios cargados: " + usuarios.size(), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            tvResult.setText("Error al cargar usuarios: " + e.getMessage());
            Toast.makeText(requireContext(), "Error al cargar usuarios", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (userDao != null) {
            userDao.close();
        }
    }
}
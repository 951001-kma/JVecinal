package com.koma.jvecinal.models;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.koma.jvecinal.R;
import com.koma.jvecinal.database.UserDao;

public class InsertFragment extends Fragment {

    private EditText etNombre, etDocIdentidad, etDomicilio, etTelefono;
    private Button btnRegistrar;

    private CheckBox cbActivo;
    private TextView textViewResultado;
    private UserDao userDao;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_insert, c, false);
        return v;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inicializar vistas
        initViews(view);

        // Inicializar UserDao
        userDao = new UserDao(requireContext());

        // Configurar listeners de botones
        setupButtonListeners();

    }

    private void initViews(View v) {
        etNombre = v.findViewById(R.id.etNombre);
        etDocIdentidad = v.findViewById(R.id.etDocIdentidad);
        etDomicilio = v.findViewById(R.id.etDomicilio);
        etTelefono = v.findViewById(R.id.etTelefono);
        cbActivo = v.findViewById(R.id.cbActivo);
        btnRegistrar = v.findViewById(R.id.btnRegistrar);
        textViewResultado = v.findViewById(R.id.textViewResultado);
    }

    private void setupButtonListeners() {
        btnRegistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addUser();
            }
        });

    }

    private void addUser() {
        if (validateForm()) {
            User user = createUserFromForm();

            // Agregar timestamp de creación si es necesario
            user.setCreatedAt(String.valueOf(System.currentTimeMillis()));

            long result = userDao.addUser(user);

            if (result != -1) {
                textViewResultado.setText("✅ Usuario registrado exitosamente." +
                        "\nID: " + result +
                        "\nNombre: " + user.getName() +
                        "\nDNI: " + user.getDni() +
                        "\nDomicilio: " + user.getAddress() +
                        "\nTelefono: " + user.getPhone());
                Toast.makeText(requireContext(), "Usuario agregado exitosamente. ID: " + result, Toast.LENGTH_SHORT).show();
                clearForm();

            } else {
                textViewResultado.setText("❌ Error al registrar usuario" + user.getName());
                Toast.makeText(requireContext(), "Error al agregar usuario. ¿DNI duplicado?", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private User createUserFromForm() {
        String name = etNombre.getText().toString().trim();
        String dni = etDocIdentidad.getText().toString().trim();
        String address = etDomicilio.getText().toString().trim();
        int phone = Integer.parseInt(etTelefono.getText().toString().trim());
        int active = cbActivo.isChecked() ? 1 : 0;

        return new User(name, dni, address, phone, active);
    }

    private boolean validateForm() {
        if (etNombre.getText().toString().trim().isEmpty()) {
            etNombre.setError("El nombre es requerido");
            return false;
        }

        if (etDocIdentidad.getText().toString().trim().isEmpty()) {
            etDocIdentidad.setError("El DNI es requerido");
            return false;
        }

        if (etDomicilio.getText().toString().trim().isEmpty()) {
            etDomicilio.setError("El domicilio es requerida");
            return false;
        }

        try {
            String s = etDocIdentidad.getText()==null? "" : etDocIdentidad.getText().toString().trim().toUpperCase();
            if (s.length() != 8) {
                etDocIdentidad.setError("El DNI debe contener 8 digitos");
                return false;
            }
        } catch (NumberFormatException e) {
            etDocIdentidad.setError("El DNI debe ser un número válido");
            return false;
        }

        return true;
    }


    private void clearForm() {
        etNombre.setText("");
        etDocIdentidad.setText("");
        etDomicilio.setText("");
        etTelefono.setText("");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (userDao != null) {
            userDao.close();
        }
    }
}
package com.koma.jvecinal.models;

import androidx.fragment.app.Fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.koma.jvecinal.R;
import com.koma.jvecinal.database.UserDao;

import java.util.List;

public class ManagementFragment extends Fragment {

    private EditText etDocIdentidad, etNombre, etDomicilio, etTelefono;
    private CheckBox cbActivo;
    private Button btnConsultar, btnActualizar, btnEliminar;
    private TextView textViewResultado;

    private UserDao userDao;
    private User currentUser = null;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_management, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);

        // Inicializar UserDao
        userDao = new UserDao(requireContext());

        // Verificar estado de la base de datos
        Log.d("ManagementFragment", "Base de datos abierta: " + userDao.isDatabaseOpen());

        // DEBUG: Mostrar estado de la base de datos
        userDao.debugAllUsers();

        setupButtonListeners();
    }

    private void consultUser() {
        String dni = etDocIdentidad.getText().toString().trim();

        if (dni.isEmpty()) {
            etDocIdentidad.setError("Ingrese un DNI");
            return;
        }

        if (dni.length() != 8) {
            etDocIdentidad.setError("El DNI debe tener 8 dígitos");
            return;
        }

        try {
            // DEBUG: Mostrar estado de la BD antes de consultar
            Log.d("ManagementFragment", "Estado BD antes de consultar: " + userDao.isDatabaseOpen());

            // Buscar usuario por DNI
            currentUser = userDao.getUserByDni(dni);

            if (currentUser != null) {
                // Llenar los campos con los datos del usuario
                etNombre.setText(currentUser.getName());
                etDomicilio.setText(currentUser.getAddress());
                etTelefono.setText(String.valueOf(currentUser.getPhone()));
                cbActivo.setChecked(currentUser.getActive() == 1);

                textViewResultado.setText("Usuario encontrado: " + currentUser.getName());
                Toast.makeText(requireContext(), "Usuario encontrado", Toast.LENGTH_SHORT).show();
            } else {
                clearForm();
                textViewResultado.setText("Usuario no encontrado con DNI: " + dni);
                Toast.makeText(requireContext(), "Usuario no encontrado", Toast.LENGTH_SHORT).show();

                // DEBUG: Mostrar todos los usuarios para verificar
                userDao.debugAllUsers();
            }
        } catch (Exception e) {
            textViewResultado.setText("Error al consultar: " + e.getMessage());
            Toast.makeText(requireContext(), "Error al consultar", Toast.LENGTH_SHORT).show();
            Log.e("ManagementFragment", "Error en consultarUsuario: " + e.getMessage());
        }
    }

    private void initViews(View view) {
        etDocIdentidad = view.findViewById(R.id.etDocIdentidad);
        etNombre = view.findViewById(R.id.etNombre);
        etDomicilio = view.findViewById(R.id.etDomicilio);
        etTelefono = view.findViewById(R.id.etTelefono);
        cbActivo = view.findViewById(R.id.cbActivo);
        btnConsultar = view.findViewById(R.id.btnConsultar);
        btnActualizar = view.findViewById(R.id.btnActualizar);
        btnEliminar = view.findViewById(R.id.btnEliminar);
        textViewResultado = view.findViewById(R.id.textViewResultado);
    }

    private void setupButtonListeners() {
        btnConsultar.setOnClickListener(v -> consultUser());
        btnActualizar.setOnClickListener(v -> updateUser());
        btnEliminar.setOnClickListener(v -> deletedUser());
    }

    private void updateUser() {
        if (currentUser == null) {
            textViewResultado.setText("Primero consulte un usuario");
            Toast.makeText(requireContext(), "Debe consultar un usuario primero", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validateForm()) {
            return;
        }

        try {
            // Actualizar los datos del usuario actual
            currentUser.setName(etNombre.getText().toString().trim());
            currentUser.setAddress(etDomicilio.getText().toString().trim());
            currentUser.setPhone(Integer.parseInt(etTelefono.getText().toString().trim()));
            currentUser.setActive(cbActivo.isChecked() ? 1 : 0);

            int result = userDao.updateUser(currentUser);

            if (result > 0) {
                textViewResultado.setText("Usuario actualizado correctamente");
                Toast.makeText(requireContext(), "Usuario actualizado", Toast.LENGTH_SHORT).show();
                clearForm();
                currentUser = null;
            } else {
                textViewResultado.setText("Error al actualizar usuario");
                Toast.makeText(requireContext(), "Error al actualizar", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            etTelefono.setError("Teléfono debe ser numérico");
        } catch (Exception e) {
            textViewResultado.setText("Error: " + e.getMessage());
            Toast.makeText(requireContext(), "Error al actualizar", Toast.LENGTH_SHORT).show();
        }
    }

    private void deletedUser() {
        if (currentUser == null) {
            textViewResultado.setText("Primero consulte un usuario");
            Toast.makeText(requireContext(), "Debe consultar un usuario primero", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int result = userDao.deleteUser(currentUser.getId());

            if (result > 0) {
                textViewResultado.setText("Usuario eliminado correctamente");
                Toast.makeText(requireContext(), "Usuario eliminado", Toast.LENGTH_SHORT).show();
                clearForm();
                currentUser = null;
            } else {
                textViewResultado.setText("Error al eliminar usuario");
                Toast.makeText(requireContext(), "Error al eliminar", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            textViewResultado.setText("Error: " + e.getMessage());
            Toast.makeText(requireContext(), "Error al eliminar", Toast.LENGTH_SHORT).show();
        }
    }

    private void viewallUsers() {
        try {
            List<User> usuarios = userDao.getAllUsers();

            if (usuarios.isEmpty()) {
                textViewResultado.setText("No hay usuarios registrados");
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

                textViewResultado.setText(sb.toString());
                Toast.makeText(requireContext(), "Usuarios cargados: " + usuarios.size(), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            textViewResultado.setText("Error al cargar usuarios: " + e.getMessage());
            Toast.makeText(requireContext(), "Error al cargar usuarios", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateForm() {
        if (etNombre.getText().toString().trim().isEmpty()) {
            etNombre.setError("El nombre es requerido");
            return false;
        }

        if (etDomicilio.getText().toString().trim().isEmpty()) {
            etDomicilio.setError("El domicilio es requerido");
            return false;
        }

        if (etTelefono.getText().toString().trim().isEmpty()) {
            etTelefono.setError("El teléfono es requerido");
            return false;
        }

        try {
            Integer.parseInt(etTelefono.getText().toString().trim());
        } catch (NumberFormatException e) {
            etTelefono.setError("El teléfono debe ser numérico");
            return false;
        }

        return true;
    }

    private void clearForm() {
        etNombre.setText("");
        etDomicilio.setText("");
        etTelefono.setText("");
        cbActivo.setChecked(true);
        textViewResultado.setText("Campos limpiados");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (userDao != null) {
            userDao.close();
            Log.d("ManagementFragment", "UserDao cerrado en onDestroyView");
        }
    }
}
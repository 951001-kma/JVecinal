package com.koma.jvecinal.models;

import androidx.fragment.app.Fragment;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.koma.jvecinal.R;
import com.koma.jvecinal.database.PaymentDao;
import com.koma.jvecinal.database.UserDao;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PaymentFragment extends Fragment {

    private EditText etDocIdentidad, etPago, etPeriodo;
    private ProgressBar progressBar;
    private Button btnRegistrar;
    private TextView textViewResultado;
    private PaymentDao paymentDao;
    private UserDao userDao;
    private Calendar calendar;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_payment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inicializar vistas
        initViews(view);

        // Inicializar DAOs
        paymentDao = new PaymentDao(requireContext());
        userDao = new UserDao(requireContext());

        // Inicializar calendario
        calendar = Calendar.getInstance();

        // Configurar listeners
        setupListeners();

        // Establecer período actual por defecto
        setDefaultPeriod();
    }

    private void initViews(View view) {
        etDocIdentidad = view.findViewById(R.id.etDocIdentidad);
        etPago = view.findViewById(R.id.etPago);
        etPeriodo = view.findViewById(R.id.etPeriodo);
        progressBar = view.findViewById(R.id.progressBar);
        btnRegistrar = view.findViewById(R.id.btnRegistrar);
        textViewResultado = view.findViewById(R.id.textViewResultado);
    }

    private void setupListeners() {
        // Listener para el campo período (selector de fecha)
        etPeriodo.setOnClickListener(v -> showDatePickerDialog());

        // Listener para el campo período (evitar edición manual)
        etPeriodo.setFocusable(false);
        etPeriodo.setClickable(true);

        // Listener para el botón registrar
        btnRegistrar.setOnClickListener(v -> registerPayment());
    }

    private void setDefaultPeriod() {
        // Establecer el período actual (mes-año actual)
        SimpleDateFormat sdf = new SimpleDateFormat("MM-yyyy", Locale.getDefault());
        String currentPeriod = sdf.format(new Date());
        etPeriodo.setText(currentPeriod);
    }

    private void showDatePickerDialog() {
        // Usar el mes y año actual como valores por defecto
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, selectedYear, selectedMonth, dayOfMonth) -> {
                    // Ignorar el día, solo usar mes y año
                    calendar.set(selectedYear, selectedMonth, 1);

                    // Formatear como MM-yyyy
                    SimpleDateFormat sdf = new SimpleDateFormat("MM-yyyy", Locale.getDefault());
                    String formattedDate = sdf.format(calendar.getTime());
                    etPeriodo.setText(formattedDate);
                },
                year, month, 1 // Día 1 para evitar problemas
        );

        // Configurar para mostrar solo año y mes
        datePickerDialog.setTitle("Seleccionar período");
        datePickerDialog.show();
    }

    private void registerPayment() {
        String dni = etDocIdentidad.getText() != null ? etDocIdentidad.getText().toString().trim() : "";
        String montoStr = etPago.getText() != null ? etPago.getText().toString().trim() : "";
        String periodo = etPeriodo.getText() != null ? etPeriodo.getText().toString().trim() : "";

        if (!validateForm(dni, montoStr, periodo)) {
            return;
        }

        try {
            // Verificar que el usuario existe
            if (!userDao.existeUsuario(dni)) {
                textViewResultado.setText("Error: No existe usuario con DNI " + dni);
                Toast.makeText(requireContext(), "Usuario no encontrado", Toast.LENGTH_SHORT).show();
                return;
            }

            double monto = Double.parseDouble(montoStr);

            Payment payment = new Payment();
            payment.setDni(dni);
            payment.setAmount(monto);
            payment.setPeriod(periodo);
            payment.setCreatedAt(String.valueOf(System.currentTimeMillis()));

            // Registrar pago
            long result = paymentDao.addPayment(payment);

            if (result > 0) {
                textViewResultado.setText("✅ Pago registrado exitosamente. ID: " + result);
                Toast.makeText(requireContext(), "Pago registrado", Toast.LENGTH_SHORT).show();
                clearForm();
                setDefaultPeriod();

            } else if (result == -2) {
                // Pago duplicado
                textViewResultado.setText("❌ Ya existe un pago para DNI " + dni + " en el período " + periodo);
                Toast.makeText(requireContext(), "Pago duplicado", Toast.LENGTH_SHORT).show();

            } else {
                textViewResultado.setText("❌ Error al registrar pago");
                Toast.makeText(requireContext(), "Error al registrar pago", Toast.LENGTH_SHORT).show();
            }

        } catch (NumberFormatException e) {
            etPago.setError("Monto debe ser un número válido");
        } catch (Exception e) {
            textViewResultado.setText("Error: " + e.getMessage());
            Toast.makeText(requireContext(), "Error inesperado", Toast.LENGTH_SHORT).show();
            Log.e("PaymentFragment", "Error en registrarPago: " + e.getMessage());
        }
    }

    private boolean validateForm(String dni, String montoStr, String periodo) {
        if (dni.isEmpty()) {
            etDocIdentidad.setError("Ingrese DNI");
            return false;
        }

        if (dni.length() != 8) {
            etDocIdentidad.setError("DNI debe tener 8 dígitos");
            return false;
        }

        if (montoStr.isEmpty()) {
            etPago.setError("Ingrese monto");
            return false;
        }

        try {
            double monto = Double.parseDouble(montoStr);
            if (monto <= 0) {
                etPago.setError("Monto debe ser mayor a 0");
                return false;
            }
        } catch (NumberFormatException e) {
            etPago.setError("Monto debe ser numérico");
            return false;
        }

        if (periodo.isEmpty()) {
            etPeriodo.setError("Seleccione período");
            return false;
        }

        // Validar formato MM-yyyy
        if (!periodo.matches("^(0[1-9]|1[0-2])-\\d{4}$")) {
            etPeriodo.setError("Formato debe ser MM-AAAA (ej: 01-2024)");
            return false;
        }

        return true;
    }

    private void clearForm() {
        etDocIdentidad.setText("");
        etPago.setText("");
        progressBar.setProgress(0);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (paymentDao != null) {
            paymentDao.close();
        }
        if (userDao != null) {
            userDao.close();
        }
    }
}

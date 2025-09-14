package com.koma.jvecinal.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.koma.jvecinal.models.Payment;

import java.util.ArrayList;
import java.util.List;

public class PaymentDao {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;
    private Context context;
    private boolean isDatabaseOpen = false;

    public PaymentDao(Context context) {
        this.context = context;
        this.dbHelper = DatabaseHelper.getInstance(context);
        openDatabase();
    }

    private void openDatabase() {
        try {
            if (db == null || !db.isOpen()) {
                db = dbHelper.getWritableDatabase();
                isDatabaseOpen = true;
                Log.d("PaymentDao", "Base de datos abierta correctamente");
            }
        } catch (Exception e) {
            Log.e("PaymentDao", "Error al abrir base de datos: " + e.getMessage());
        }
    }

    private void ensureDatabaseOpen() {
        if (db == null || !db.isOpen()) {
            openDatabase();
        }
    }

    public long addPayment(Payment payment) {
        ensureDatabaseOpen();

        if (db == null || !db.isOpen()) {
            Log.e("PaymentDao", "Base de datos no disponible");
            return -1;
        }

        try {
            // ✅ Validar si ya existe un pago para el mismo DNI y período
            if (verificarPagoDuplicado(payment.getDni(), payment.getPeriod())) {
                Log.e("PaymentDao", "❌ Pago duplicado: Ya existe un pago para DNI " +
                        payment.getDni() + " en el período " + payment.getPeriod());
                return -2; // Código especial para pago duplicado
            }

            ContentValues values = new ContentValues();
            values.put("dni", payment.getDni());
            values.put("monto", payment.getAmount());
            values.put("periodo_facturacion", payment.getPeriod());
            values.put("fecha_creacion", payment.getCreatedAt());

            Log.d("PaymentDao", "Insertando pago - DNI: " + payment.getDni() +
                    ", Periodo: " + payment.getPeriod() + ", Monto: " + payment.getAmount());

            long result = db.insert("pagos", null, values);

            if (result == -1) {
                Log.e("PaymentDao", "❌ Error en inserción");
            } else {
                Log.d("PaymentDao", "✅ Pago registrado exitosamente. ID: " + result);
            }

            return result;

        } catch (Exception e) {
            Log.e("PaymentDao", "❌ Excepción: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }

    public List<Payment> getPaymentsByDni(String dni) {
        ensureDatabaseOpen();
        List<Payment> payments = new ArrayList<>();

        if (db == null || !db.isOpen()) {
            return payments;
        }

        Cursor cursor = null;
        try {
            String selection = DatabaseContract.PaymentEntry.COLUMN_DNI + " = ?";
            String[] selectionArgs = { dni };

            cursor = db.query(
                    DatabaseContract.PaymentEntry.TABLE_NAME,
                    null,
                    selection,
                    selectionArgs,
                    null, null,
                    DatabaseContract.PaymentEntry.COLUMN_CREATED_AT + " DESC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Payment payment = new Payment();
                    payment.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.PaymentEntry.COLUMN_ID)));
                    payment.setDni(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.PaymentEntry.COLUMN_DNI)));
                    payment.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseContract.PaymentEntry.COLUMN_AMOUNT)));
                    payment.setPeriod(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.PaymentEntry.COLUMN_PERIOD)));
                    payment.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.PaymentEntry.COLUMN_CREATED_AT)));

                    payments.add(payment);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("PaymentDao", "Error al obtener pagos: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return payments;
    }

    public void close() {
        if (db != null && db.isOpen()) {
            db.close();
            isDatabaseOpen = false;
        }
    }

    public void debugPaymentTable() {
        ensureDatabaseOpen();

        if (db == null || !db.isOpen()) {
            Log.e("PaymentDao", "Base de datos no disponible para debug");
            return;
        }

        try {
            // Verificar si la tabla existe
            Cursor cursor = db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                    new String[]{DatabaseContract.PaymentEntry.TABLE_NAME}
            );

            boolean tableExists = cursor.getCount() > 0;
            cursor.close();

            Log.d("PaymentDao", "Tabla 'payments' existe: " + tableExists);

            if (tableExists) {
                // Verificar estructura de la tabla
                Cursor tableInfo = db.rawQuery("PRAGMA table_info(" + DatabaseContract.PaymentEntry.TABLE_NAME + ")", null);
                Log.d("PaymentDao", "=== ESTRUCTURA DE LA TABLA ===");
                if (tableInfo != null && tableInfo.moveToFirst()) {
                    do {
                        String columnName = tableInfo.getString(tableInfo.getColumnIndexOrThrow("name"));
                        String columnType = tableInfo.getString(tableInfo.getColumnIndexOrThrow("type"));
                        Log.d("PaymentDao", "Columna: " + columnName + " - Tipo: " + columnType);
                    } while (tableInfo.moveToNext());
                }
                if (tableInfo != null) {
                    tableInfo.close();
                }

                // Contar registros existentes
                Cursor countCursor = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseContract.PaymentEntry.TABLE_NAME, null);
                if (countCursor != null && countCursor.moveToFirst()) {
                    int count = countCursor.getInt(0);
                    Log.d("PaymentDao", "Total de pagos registrados: " + count);
                }
                if (countCursor != null) {
                    countCursor.close();
                }
            }

        } catch (Exception e) {
            Log.e("PaymentDao", "Error en debugPaymentTable: " + e.getMessage());
        }
    }

    public boolean verificarPagoDuplicado(String dni, String periodo) {
        ensureDatabaseOpen();

        if (db == null || !db.isOpen()) {
            Log.e("PaymentDao", "Base de datos no disponible para verificar duplicados");
            return false;
        }

        Cursor cursor = null;
        try {
            String query = "SELECT COUNT(*) FROM pagos WHERE dni = ? AND periodo_facturacion = ?";
            String[] selectionArgs = {dni, periodo};

            cursor = db.rawQuery(query, selectionArgs);

            if (cursor != null && cursor.moveToFirst()) {
                int count = cursor.getInt(0);
                Log.d("PaymentDao", "Pagos existentes para DNI " + dni + " y período " + periodo + ": " + count);
                return count > 0;
            }

            return false;

        } catch (Exception e) {
            Log.e("PaymentDao", "Error verificando pago duplicado: " + e.getMessage());
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }
}
package com.koma.jvecinal.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.koma.jvecinal.models.User;

import java.util.ArrayList;
import java.util.List;

public class UserDao {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;
    private Context context;
    private boolean isDatabaseOpen = false;

    public UserDao(Context context) {
        this.context = context;
        this.dbHelper = DatabaseHelper.getInstance(context);
        openDatabase(); // Abrir la conexión al crear el DAO
    }

    private void openDatabase() {
        try {
            if (db == null || !db.isOpen()) {
                db = dbHelper.getWritableDatabase();
                isDatabaseOpen = true;
                Log.d("UserDao", "Base de datos abierta correctamente");
            }
        } catch (Exception e) {
            Log.e("UserDao", "Error al abrir base de datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void ensureDatabaseOpen() {
        if (db == null || !db.isOpen()) {
            Log.w("UserDao", "Base de datos cerrada, reabriendo...");
            openDatabase();
        }
    }

    public User getUserByDni(String dni) {
        ensureDatabaseOpen(); // Asegurar que la BD esté abierta

        if (db == null || !db.isOpen()) {
            Log.e("UserDao", "Base de datos no disponible después de ensureDatabaseOpen");
            return null;
        }

        Log.d("UserDao", "Buscando usuario con DNI: " + dni);

        Cursor cursor = null;
        try {
            String selection = DatabaseContract.UserEntry.COLUMN_DNI + " = ?";
            String[] selectionArgs = { dni.trim() };

            cursor = db.query(
                    DatabaseContract.UserEntry.TABLE_NAME,
                    null,
                    selection,
                    selectionArgs,
                    null, null, null
            );

            Log.d("UserDao", "Cursor count: " + (cursor != null ? cursor.getCount() : "null"));

            if (cursor != null && cursor.moveToFirst()) {
                User user = new User();
                user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_ID)));
                user.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_NAME)));
                user.setDni(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_DNI)));
                user.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_ADDRESS)));
                user.setPhone(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_PHONE)));
                user.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_ACTIVE)));
                user.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_CREATED_AT)));

                Log.d("UserDao", "Usuario encontrado: " + user.getName());
                return user;
            } else {
                Log.d("UserDao", "No se encontró usuario con DNI: " + dni);
            }
            return null;

        } catch (Exception e) {
            Log.e("UserDao", "Error al obtener usuario por DNI: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public long addUser(User user) {
        ensureDatabaseOpen();

        if (db == null || !db.isOpen()) {
            Log.e("UserDao", "Base de datos no disponible para addUser");
            return -1;
        }

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseContract.UserEntry.COLUMN_NAME, user.getName());
            values.put(DatabaseContract.UserEntry.COLUMN_DNI, user.getDni());
            values.put(DatabaseContract.UserEntry.COLUMN_ADDRESS, user.getAddress());
            values.put(DatabaseContract.UserEntry.COLUMN_PHONE, user.getPhone());
            values.put(DatabaseContract.UserEntry.COLUMN_ACTIVE, user.getActive());

            if (user.getCreatedAt() != null) {
                values.put(DatabaseContract.UserEntry.COLUMN_CREATED_AT, user.getCreatedAt());
            }

            long result = db.insert(DatabaseContract.UserEntry.TABLE_NAME, null, values);
            Log.d("UserDao", "Resultado de inserción: " + result);
            return result;

        } catch (Exception e) {
            Log.e("UserDao", "Error al agregar usuario: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }

    public List<User> getAllUsers() {
        ensureDatabaseOpen();

        List<User> users = new ArrayList<>();
        if (db == null || !db.isOpen()) {
            Log.e("UserDao", "Base de datos no disponible para getAllUsers");
            return users;
        }

        Cursor cursor = null;
        try {
            cursor = db.query(
                    DatabaseContract.UserEntry.TABLE_NAME,
                    null, null, null, null, null,
                    DatabaseContract.UserEntry.COLUMN_CREATED_AT + " DESC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    User user = new User();
                    user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_ID)));
                    user.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_NAME)));
                    user.setDni(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_DNI)));
                    user.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_ADDRESS)));
                    user.setPhone(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_PHONE)));
                    user.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_ACTIVE)));
                    user.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_CREATED_AT)));

                    users.add(user);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("UserDao", "Error al obtener usuarios: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        Log.d("UserDao", "Usuarios obtenidos: " + users.size());
        return users;
    }

    public int updateUser(User user) {
        ensureDatabaseOpen();

        if (db == null || !db.isOpen()) {
            Log.e("UserDao", "Base de datos no disponible para updateUser");
            return 0;
        }

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseContract.UserEntry.COLUMN_NAME, user.getName());
            values.put(DatabaseContract.UserEntry.COLUMN_ADDRESS, user.getAddress());
            values.put(DatabaseContract.UserEntry.COLUMN_PHONE, user.getPhone());
            values.put(DatabaseContract.UserEntry.COLUMN_ACTIVE, user.getActive());

            String selection = DatabaseContract.UserEntry.COLUMN_ID + " = ?";
            String[] selectionArgs = { String.valueOf(user.getId()) };

            int result = db.update(
                    DatabaseContract.UserEntry.TABLE_NAME,
                    values,
                    selection,
                    selectionArgs
            );

            Log.d("UserDao", "Resultado de actualización: " + result);
            return result;

        } catch (Exception e) {
            Log.e("UserDao", "Error al actualizar usuario: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    public int deleteUser(int userId) {
        ensureDatabaseOpen();

        if (db == null || !db.isOpen()) {
            Log.e("UserDao", "Base de datos no disponible para deleteUser");
            return 0;
        }

        try {
            String selection = DatabaseContract.UserEntry.COLUMN_ID + " = ?";
            String[] selectionArgs = { String.valueOf(userId) };

            int result = db.delete(
                    DatabaseContract.UserEntry.TABLE_NAME,
                    selection,
                    selectionArgs
            );

            Log.d("UserDao", "Resultado de eliminación: " + result);
            return result;

        } catch (Exception e) {
            Log.e("UserDao", "Error al eliminar usuario: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    public void debugAllUsers() {
        ensureDatabaseOpen();

        if (db == null || !db.isOpen()) {
            Log.e("UserDao", "Base de datos no disponible para debug");
            return;
        }

        Cursor cursor = null;
        try {
            cursor = db.query(
                    DatabaseContract.UserEntry.TABLE_NAME,
                    null, null, null, null, null, null
            );

            Log.d("UserDao", "=== DEBUG: TODOS LOS USUARIOS EN LA BD ===");
            Log.d("UserDao", "Total usuarios: " + (cursor != null ? cursor.getCount() : 0));

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String dni = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_DNI));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_NAME));
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_ID));

                    Log.d("UserDao", "ID: " + id + ", DNI: " + dni + ", Nombre: " + name);
                } while (cursor.moveToNext());
            } else {
                Log.d("UserDao", "No hay usuarios en la base de datos");
            }
            Log.d("UserDao", "=== FIN DEBUG ===");

        } catch (Exception e) {
            Log.e("UserDao", "Error en debugAllUsers: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public void close() {
        if (db != null && db.isOpen()) {
            db.close();
            isDatabaseOpen = false;
            Log.d("UserDao", "Base de datos cerrada");
        }
    }

    public boolean isDatabaseOpen() {
        return isDatabaseOpen;
    }

    public boolean existeUsuario(String dni) {
        ensureDatabaseOpen();

        if (db == null || !db.isOpen()) {
            return false;
        }

        Cursor cursor = null;
        try {
            String selection = DatabaseContract.UserEntry.COLUMN_DNI + " = ?";
            String[] selectionArgs = { dni.trim() };

            cursor = db.query(
                    DatabaseContract.UserEntry.TABLE_NAME,
                    new String[]{DatabaseContract.UserEntry.COLUMN_DNI},
                    selection,
                    selectionArgs,
                    null, null, null
            );

            return cursor != null && cursor.getCount() > 0;

        } catch (Exception e) {
            Log.e("UserDao", "Error verificando usuario: " + e.getMessage());
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }
}
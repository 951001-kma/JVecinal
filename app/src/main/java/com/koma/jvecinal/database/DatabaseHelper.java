package com.koma.jvecinal.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "DBJuntaVecinal.db";
    private static final int DATABASE_VERSION = 3;

    // Sentencias SQL usando la clase Contract
    private static final String SQL_CREATE_USER_TABLE =
            "CREATE TABLE " + DatabaseContract.UserEntry.TABLE_NAME + " (" +
                    DatabaseContract.UserEntry.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    DatabaseContract.UserEntry.COLUMN_NAME + " TEXT NOT NULL, " +
                    DatabaseContract.UserEntry.COLUMN_DNI + " TEXT UNIQUE NOT NULL, " +
                    DatabaseContract.UserEntry.COLUMN_ADDRESS + " TEXT NOT NULL, " +
                    DatabaseContract.UserEntry.COLUMN_PHONE + " INTEGER NOT NULL, " +
                    DatabaseContract.UserEntry.COLUMN_ACTIVE + " INTEGER DEFAULT 0, " +
                    DatabaseContract.UserEntry.COLUMN_CREATED_AT + " TEXT " +
                    ")";

    private static final String SQL_CREATE_PAYMENT_TABLE =
            "CREATE TABLE " + DatabaseContract.PaymentEntry.TABLE_NAME + " (" +
                    DatabaseContract.PaymentEntry.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    DatabaseContract.PaymentEntry.COLUMN_DNI + " TEXT NOT NULL, " +
                    DatabaseContract.PaymentEntry.COLUMN_AMOUNT + " REAL NOT NULL, " +
                    DatabaseContract.PaymentEntry.COLUMN_PERIOD + " TEXT NOT NULL, " +
                    DatabaseContract.PaymentEntry.COLUMN_CREATED_AT + " TEXT " +
                    ")";

    private static final String SQL_DELETE_USER_TABLE =
            "DROP TABLE IF EXISTS " + DatabaseContract.UserEntry.TABLE_NAME;

    private static final String SQL_DELETE_PAYMENT_TABLE =
            "DROP TABLE IF EXISTS " + DatabaseContract.PaymentEntry.TABLE_NAME;

    // Patrón Singleton
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            db.execSQL(SQL_CREATE_USER_TABLE);
            Log.d(TAG, "Tabla 'users' creada exitosamente");

            db.execSQL(SQL_CREATE_PAYMENT_TABLE);
            Log.d(TAG, "Tabla 'payments' creada exitosamente");

        } catch (Exception e) {
            Log.e(TAG, "Error creando tablas: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            Log.d(TAG, "Actualizando base de datos de versión " + oldVersion + " a " + newVersion);

            db.execSQL(SQL_DELETE_PAYMENT_TABLE);
            db.execSQL(SQL_DELETE_USER_TABLE);

            onCreate(db);

            Log.d(TAG, "Base de datos actualizada exitosamente");

        } catch (Exception e) {
            Log.e(TAG, "Error actualizando base de datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        Log.d(TAG, "Base de datos abierta");

        // Verificar si las tablas existen
        if (!isTableExists(db, DatabaseContract.UserEntry.TABLE_NAME)) {
            Log.e(TAG, "La tabla 'users' NO existe, recreando...");
            onCreate(db);
        } else {
            Log.d(TAG, "La tabla 'users' existe correctamente");
        }

        if (!isTableExists(db, DatabaseContract.PaymentEntry.TABLE_NAME)) {
            Log.e(TAG, "La tabla 'payments' NO existe, recreando...");
            onCreate(db);
        } else {
            Log.d(TAG, "La tabla 'payments' existe correctamente");
        }

        if (!db.isReadOnly()) {
            // Habilitar claves foráneas
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    // Método para verificar si una tabla existe
    public boolean isTableExists(SQLiteDatabase db, String tableName) {
        try {
            String query = "SELECT name FROM sqlite_master WHERE type='table' AND name=?";
            Cursor cursor = db.rawQuery(query, new String[]{tableName});
            boolean exists = cursor.getCount() > 0;
            cursor.close();

            Log.d(TAG, "Tabla '" + tableName + "' existe: " + exists);
            return exists;

        } catch (Exception e) {
            Log.e(TAG, "Error verificando tabla '" + tableName + "': " + e.getMessage());
            return false;
        }
    }

    // Método para forzar la verificación y creación de tablas
    public void ensureTablesExist() {
        SQLiteDatabase db = getWritableDatabase();
        try {
            if (!isTableExists(db, DatabaseContract.UserEntry.TABLE_NAME)) {
                Log.w(TAG, "Forzando creación de tabla 'users'");
                db.execSQL(SQL_CREATE_USER_TABLE);
            }

            if (!isTableExists(db, DatabaseContract.PaymentEntry.TABLE_NAME)) {
                Log.w(TAG, "Forzando creación de tabla 'payments'");
                db.execSQL(SQL_CREATE_PAYMENT_TABLE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error asegurando tablas: " + e.getMessage());
        }
    }
}
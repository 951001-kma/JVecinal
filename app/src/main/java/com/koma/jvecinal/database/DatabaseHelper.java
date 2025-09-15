package com.koma.jvecinal.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.io.*;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "DBJuntaVecinal.db";
    private static final int DATABASE_VERSION = 3;

    private final Context context;
    private final String internalDbPath;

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
        this.context = context;
        this.internalDbPath = context.getDatabasePath(DATABASE_NAME).getAbsolutePath();
    }

    // Metodo para inicializar la base de datos (copiar desde assets si es necesario)
    public void initializeDatabase() {
        try {
            if (!isDatabaseCopied()) {
                Log.d(TAG, "Base de datos no encontrada, copiando desde assets...");
                copyDatabaseFromAssets();
                Log.d(TAG, "Base de datos copiada exitosamente desde assets");
            } else {
                Log.d(TAG, "Base de datos ya existe, no se requiere copia");
            }
        } catch (IOException e) {
            Log.e(TAG, "Error copiando base de datos desde assets: " + e.getMessage());
            // Si falla la copia, creamos las tablas manualmente
            SQLiteDatabase db = getWritableDatabase();
            onCreate(db);
            db.close();
        }
    }

    // Verificar si la base de datos ya fue copiada
    private boolean isDatabaseCopied() {
        File dbFile = new File(internalDbPath);
        return dbFile.exists();
    }

    // Copiar base de datos desde assets al directorio interno
    private void copyDatabaseFromAssets() throws IOException {
        // Crear directorio de databases si no existe
        File dbDirectory = new File(internalDbPath).getParentFile();
        if (!dbDirectory.exists()) {
            if (!dbDirectory.mkdirs()) {
                throw new IOException("No se pudo crear el directorio de la base de datos");
            }
        }

        InputStream inputStream = null;
        OutputStream outputStream = null;

        try {
            // Abrir archivo desde assets
            inputStream = context.getAssets().open(DATABASE_NAME);

            // Crear archivo en almacenamiento interno
            outputStream = new FileOutputStream(internalDbPath);

            // Copiar el archivo
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

        } finally {
            // Cerrar streams
            if (inputStream != null) {
                inputStream.close();
            }
            if (outputStream != null) {
                outputStream.flush();
                outputStream.close();
            }
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            db.execSQL(SQL_CREATE_USER_TABLE);
            Log.d(TAG, "Tabla 'users' creada exitosamente");

            db.execSQL(SQL_CREATE_PAYMENT_TABLE);
            Log.d(TAG, "Tabla 'payments' creada exitosamente");

            // Insertar datos iniciales si es necesario
            insertInitialData(db);

        } catch (Exception e) {
            Log.e(TAG, "Error creando tablas: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Insertar datos iniciales (solo si no usas base de datos predefinida)
    private void insertInitialData(SQLiteDatabase db) {
        try {
            // Aquí puedes insertar datos de ejemplo si lo deseas
            Log.d(TAG, "Datos iniciales insertados (si aplica)");
        } catch (Exception e) {
            Log.e(TAG, "Error insertando datos iniciales: " + e.getMessage());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            Log.d(TAG, "Actualizando base de datos de versión " + oldVersion + " a " + newVersion);

            // Backup de datos importantes antes de eliminar
            backupImportantData(db);

            db.execSQL(SQL_DELETE_PAYMENT_TABLE);
            db.execSQL(SQL_DELETE_USER_TABLE);

            onCreate(db);

            // Restaurar datos backup si es necesario
            restoreBackupData(db);

            Log.d(TAG, "Base de datos actualizada exitosamente");

        } catch (Exception e) {
            Log.e(TAG, "Error actualizando base de datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Métodos de backup (opcionales, para migraciones)
    private void backupImportantData(SQLiteDatabase db) {
        // Implementar backup si es necesario para migraciones
    }

    private void restoreBackupData(SQLiteDatabase db) {
        // Implementar restauración si es necesario
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        Log.d(TAG, "Base de datos abierta");

        // Verificar si las tablas existen
        if (!isTableExists(db, DatabaseContract.UserEntry.TABLE_NAME)) {
            Log.w(TAG, "La tabla 'users' NO existe, recreando...");
            db.execSQL(SQL_CREATE_USER_TABLE);
        }

        if (!isTableExists(db, DatabaseContract.PaymentEntry.TABLE_NAME)) {
            Log.w(TAG, "La tabla 'payments' NO existe, recreando...");
            db.execSQL(SQL_CREATE_PAYMENT_TABLE);
        }

        if (!db.isReadOnly()) {
            // Habilitar claves foráneas
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    // Metodo para verificar si una tabla existe
    public boolean isTableExists(SQLiteDatabase db, String tableName) {
        Cursor cursor = null;
        try {
            String query = "SELECT name FROM sqlite_master WHERE type='table' AND name=?";
            cursor = db.rawQuery(query, new String[]{tableName});
            boolean exists = cursor.getCount() > 0;
            return exists;
        } catch (Exception e) {
            Log.e(TAG, "Error verificando tabla '" + tableName + "': " + e.getMessage());
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // Metodo para forzar la verificación y creación de tablas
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
        } finally {
            db.close();
        }
    }

    // Metodo para obtener la base de datos ya copiada
    public SQLiteDatabase getImportedDatabase() {
        return SQLiteDatabase.openDatabase(internalDbPath, null, SQLiteDatabase.OPEN_READWRITE);
    }

    // Verificar si la base de datos en assets existe
    public boolean hasPredefinedDatabase() {
        try {
            context.getAssets().open(DATABASE_NAME).close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
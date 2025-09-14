package com.koma.jvecinal.database;
public final class DatabaseContract {
    private DatabaseContract() {}

    public static class UserEntry {
        public static final String TABLE_NAME = "usuarios";
        public static final String COLUMN_ID = "id";
        public static final String COLUMN_NAME = "nombre";
        public static final String COLUMN_DNI = "dni";
        public static final String COLUMN_ADDRESS = "domicilio";
        public static final String COLUMN_PHONE = "telefono";
        public static final String COLUMN_ACTIVE = "estado_activo";
        public static final String COLUMN_CREATED_AT = "fecha_creacion";
    }

    public static class PaymentEntry {
        public static final String TABLE_NAME = "pagos";
        public static final String COLUMN_ID = "id";
        public static final String COLUMN_DNI = "dni";
        public static final String COLUMN_AMOUNT = "monto";
        public static final String COLUMN_PERIOD = "periodo_facturacion";
        public static final String COLUMN_CREATED_AT = "fecha_creacion";
    }
}
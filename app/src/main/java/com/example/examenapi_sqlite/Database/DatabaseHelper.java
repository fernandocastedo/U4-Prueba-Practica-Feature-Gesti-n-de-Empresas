package com.example.examenapi_sqlite.Database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "empresa.db";
    private static final int DATABASE_VERSION = 1;
    public static final String TABLE_EMPRESAS = "empresas";
    public static final String COL_EMPRESA_ID= "idEmpresa";
    public static final String COL_EMPRESA_NOMBRE = "nombre";
    public static final String COL_EMPRESA_TELEFONO = "telefono";
    public static final String COL_EMPRESA_DOMICILIO = "domicilio";
    public static final String COL_EMPRESA_OBSERVACIONES = "observaciones";
    public static final String COL_EMPRESA_CONTACTO = "contacto";
    public static final String COL_EMPRESA_ABREVIATURA= "abreviatura";
    public static final String COL_EMPRESA_IS_SYNCED = "is_sync";
    public static final String COL_EMPRESA_LAST_MODIFIED= "last_modified";

    public static final String TABLE_SYNC_QUEUE = "sync_queue";
    public static final String COL_SYNC_ID = "id";
    public static final String COL_SYNC_TABLE_NAME = "table_name";
    public static final String COL_SYNC_RECORD_ID = "record_id";
    public static final String COL_SYNC_ACTION = "action"; // CREATE, UPDATE, DELETE
    public static final String COL_SYNC_DATA = "data"; // JSON con los datos
    public static final String COL_SYNC_CREATED_AT = "created_at";
    public static final String COL_SYNC_ATTEMPTS = "attempts";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createEmpresaTable = "CREATE TABLE" + TABLE_EMPRESAS + "("+
                COL_EMPRESA_ID + "INTEGER PRIMARY KEY AUTOINCREMENT,"+
                COL_EMPRESA_NOMBRE + "TEXT UNIQUE NOT NULL, " +
                COL_EMPRESA_TELEFONO + "INTEGER DEFAULT 0 ," +
                COL_EMPRESA_DOMICILIO + "TEXT ," +
                COL_EMPRESA_OBSERVACIONES + "TEXT, "+
                COL_EMPRESA_CONTACTO + "INTEGER DEFAULT 0 ,"+
                COL_EMPRESA_ABREVIATURA +"TEXT ,"+
                COL_EMPRESA_IS_SYNCED + " INTEGER DEFAULT 1, " +
                COL_EMPRESA_LAST_MODIFIED + " INTEGER DEFAULT 0" +
                ")";
        db.execSQL(createEmpresaTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
}

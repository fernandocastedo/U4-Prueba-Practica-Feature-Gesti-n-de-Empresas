package com.example.examenapi_sqlite.Database.Dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.examenapi_sqlite.Database.DatabaseHelper;
import com.example.examenapi_sqlite.models.Empresa;

import java.util.ArrayList;
import java.util.List;

public class EmpresaDAO {
    private SQLiteDatabase db;

    public EmpresaDAO(SQLiteDatabase db) {
        this.db = db;
    }

    public long insertEmpresa(Empresa empresa) {
        ContentValues values = new ContentValues();
        if (empresa.getId() > 0) {
            values.put(DatabaseHelper.COL_EMPRESA_ID, empresa.getId());
        }
        values.put(DatabaseHelper.COL_EMPRESA_NOMBRE, empresa.getNombre());
        values.put(DatabaseHelper.COL_EMPRESA_TELEFONO, empresa.getTelefono());
        values.put(DatabaseHelper.COL_EMPRESA_DOMICILIO, empresa.getDomicilio());
        values.put(DatabaseHelper.COL_EMPRESA_OBSERVACIONES, empresa.getObservaciones());
        values.put(DatabaseHelper.COL_EMPRESA_CONTACTO, empresa.getContacto());
        values.put(DatabaseHelper.COL_EMPRESA_ABREVIATURA, empresa.getAbreviatura());
        values.put(DatabaseHelper.COL_EMPRESA_IS_SYNCED, empresa.getId() > 0 ? 1 : 0);
        values.put(DatabaseHelper.COL_EMPRESA_LAST_MODIFIED, System.currentTimeMillis());

        return db.insert(DatabaseHelper.TABLE_EMPRESAS, null, values);
    }
    public List<Empresa> getAllEmpresas(String search) {
        List<Empresa> empresas = new ArrayList<>();
        String selection = null;
        String[] selectionArgs = null;

        if (search != null && !search.trim().isEmpty()) {
            selection = DatabaseHelper.COL_EMPRESA_NOMBRE + " LIKE ? OR " +
                    DatabaseHelper.COL_EMPRESA_CONTACTO + " LIKE ? OR " +
                    DatabaseHelper.COL_EMPRESA_ABREVIATURA+ " LIKE ?";
            String searchPattern = "%" + search + "%";
            selectionArgs = new String[]{searchPattern, searchPattern, searchPattern};
        }

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_EMPRESAS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COL_EMPRESA_NOMBRE + " ASC"
        );

        if (cursor.moveToFirst()) {
            do {
                empresas.add(cursorToEmpresa(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();

        return empresas;
    }
    public Empresa getEmpresa(int id) {
        String selection = DatabaseHelper.COL_EMPRESA_ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_EMPRESAS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        Empresa empresa = null;
        if (cursor.moveToFirst()) {
            empresa = cursorToEmpresa(cursor);
        }
        cursor.close();

        return empresa;
    }

    private Empresa cursorToEmpresa(Cursor cursor) {
        Empresa empresa = new Empresa();
        empresa.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRESA_ID)));
        empresa.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRESA_NOMBRE)));
        empresa.setTelefono(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRESA_TELEFONO)));
        empresa.setDomicilio(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRESA_DOMICILIO)));
        empresa.setObservaciones(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRESA_OBSERVACIONES)));
        empresa.setContacto(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRESA_CONTACTO)));
        empresa.setAbreviatura(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRESA_ABREVIATURA)));
        return empresa;
    }
}

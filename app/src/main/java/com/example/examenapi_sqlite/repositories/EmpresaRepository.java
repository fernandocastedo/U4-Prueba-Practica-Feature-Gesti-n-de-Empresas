package com.example.examenapi_sqlite.repositories;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.example.examenapi_sqlite.Database.Dao.EmpresaDAO;
import com.example.examenapi_sqlite.Database.DatabaseHelper;
import com.example.examenapi_sqlite.api.ApiClient;
import com.example.examenapi_sqlite.api.EmpresasService;
import com.example.examenapi_sqlite.models.Empresa;
import com.example.examenapi_sqlite.utils.NetworkUtils;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmpresaRepository {

    private Context context;
    private DatabaseHelper dbHelper;
    private EmpresasService empresasService;

    public EmpresaRepository(Context context) {
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
        this.empresasService = ApiClient.getClient().create(EmpresasService.class);
    }
    
    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }
    
    public void getEmpresas(String search, DataCallback<List<Empresa>> callback) {
        boolean isOnline = NetworkUtils.isOnline(context);
        
        if (isOnline) {
            // Intentar obtener de la API
            getEmpresasFromApi(search, callback);
        } else {
            // Obtener de SQLite
            getEmpresasFromLocal(search, callback);
        }
    }
    
    private void getEmpresasFromApi(String search, DataCallback<List<Empresa>> callback) {
        Call<List<Empresa>> call = empresasService.getEmpresas(search, null);
        call.enqueue(new Callback<List<Empresa>>() {
            @Override
            public void onResponse(Call<List<Empresa>> call, Response<List<Empresa>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Empresa> empresas = response.body();
                    // Guardar en SQLite
                    saveEmpresasToLocal(empresas);
                    callback.onSuccess(empresas);
                } else {
                    // Si falla, intentar desde local
                    getEmpresasFromLocal(search, callback);
                }
            }
            
            @Override
            public void onFailure(Call<List<Empresa>> call, Throwable t) {
                // Si falla, intentar desde local
                getEmpresasFromLocal(search, callback);
            }
        });
    }
    
    private void getEmpresasFromLocal(String search, DataCallback<List<Empresa>> callback) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        EmpresaDAO empresaDAO = new EmpresaDAO(db);
        List<Empresa> empresas = empresaDAO.getAllEmpresas(search);
        callback.onSuccess(empresas);
    }
    
    private void saveEmpresasToLocal(List<Empresa> empresas) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        EmpresaDAO empresaDAO = new EmpresaDAO(db);
        
        for (Empresa empresa : empresas) {
            // Verificar si ya existe
            Empresa existing = empresaDAO.getEmpresa(empresa.getId());
            if (existing == null) {
                empresaDAO.insertEmpresa(empresa);
            } else {
                empresaDAO.updateEmpresa(empresa);
                empresaDAO.markAsSynced(empresa.getId());
            }
        }
    }
    
    public void createEmpresa(Empresa empresa, DataCallback<Empresa> callback) {
        boolean isOnline = NetworkUtils.isOnline(context);
        
        if (isOnline) {
            createEmpresaInApi(empresa, callback);
        } else {
            createEmpresaInLocal(empresa, callback);
        }
    }
    
    private void createEmpresaInApi(Empresa empresa, DataCallback<Empresa> callback) {
        Call<Empresa> call = empresasService.createEmpresa(empresa);
        call.enqueue(new Callback<Empresa>() {
            @Override
            public void onResponse(Call<Empresa> call, Response<Empresa> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Empresa createdEmpresa = response.body();
                    // Guardar en SQLite
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    EmpresaDAO empresaDAO = new EmpresaDAO(db);
                    empresaDAO.insertEmpresa(createdEmpresa);
                    empresaDAO.markAsSynced(createdEmpresa.getId());
                    callback.onSuccess(createdEmpresa);
                } else {
                    // Si falla, guardar localmente
                    createEmpresaInLocal(empresa, callback);
                }
            }
            
            @Override
            public void onFailure(Call<Empresa> call, Throwable t) {
                // Si falla, guardar localmente
                createEmpresaInLocal(empresa, callback);
            }
        });
    }
    
    private void createEmpresaInLocal(Empresa empresa, DataCallback<Empresa> callback) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        EmpresaDAO empresaDAO = new EmpresaDAO(db);
        long id = empresaDAO.insertEmpresa(empresa);
        empresa.setId((int) id);
        callback.onSuccess(empresa);
    }
    
    public void updateEmpresa(Empresa empresa, DataCallback<Void> callback) {
        boolean isOnline = NetworkUtils.isOnline(context);
        
        if (isOnline) {
            updateEmpresaInApi(empresa, callback);
        } else {
            updateEmpresaInLocal(empresa, callback);
        }
    }
    
    private void updateEmpresaInApi(Empresa empresa, DataCallback<Void> callback) {
        Call<Void> call = empresasService.updateEmpresa(empresa.getId(), empresa);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    // Actualizar en SQLite
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    EmpresaDAO empresaDAO = new EmpresaDAO(db);
                    empresaDAO.updateEmpresa(empresa);
                    empresaDAO.markAsSynced(empresa.getId());
                    callback.onSuccess(null);
                } else {
                    // Si falla, actualizar localmente
                    updateEmpresaInLocal(empresa, callback);
                }
            }
            
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                // Si falla, actualizar localmente
                updateEmpresaInLocal(empresa, callback);
            }
        });
    }
    
    private void updateEmpresaInLocal(Empresa empresa, DataCallback<Void> callback) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        EmpresaDAO empresaDAO = new EmpresaDAO(db);
        empresaDAO.updateEmpresa(empresa);
        callback.onSuccess(null);
    }
    
    public void deleteEmpresa(int id, DataCallback<Void> callback) {
        boolean isOnline = NetworkUtils.isOnline(context);
        
        if (isOnline) {
            deleteEmpresaInApi(id, callback);
        } else {
            deleteEmpresaInLocal(id, callback);
        }
    }
    
    private void deleteEmpresaInApi(int id, DataCallback<Void> callback) {
        Call<Void> call = empresasService.deleteEmpresa(id);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    // Eliminar de SQLite
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    EmpresaDAO empresaDAO = new EmpresaDAO(db);
                    empresaDAO.deleteEmpresa(id);
                    callback.onSuccess(null);
                } else {
                    // Si falla, eliminar localmente
                    deleteEmpresaInLocal(id, callback);
                }
            }
            
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                // Si falla, eliminar localmente
                deleteEmpresaInLocal(id, callback);
            }
        });
    }
    
    private void deleteEmpresaInLocal(int id, DataCallback<Void> callback) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        EmpresaDAO empresaDAO = new EmpresaDAO(db);
        empresaDAO.deleteEmpresa(id);
        callback.onSuccess(null);
    }
}


package com.example.examenapi_sqlite.api;

import androidx.contentpager.content.Query;

import com.example.examenapi_sqlite.models.Empresa;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface EmpresasService {

    @GET("empresas")
    Call<List<Empresa>> getEmpresas(@Query("search") String search, @Query("sortOrder") String sortOrder);

    @GET("empresas/{id}")
    Call<Empresa> getEmpresa(@Path("id") int id);

    @POST("empresas")
    Call<Empresa> createEmpresa(@Body Empresa empresa);

    @PUT("empresas/{id}")
    Call<Void> updateEmpresa(@Path("id") int id, @Body Empresa empresa);

    @DELETE("empresas/{id}")
    Call<Void> deleteEmpresa(@Path("id") int id);

}


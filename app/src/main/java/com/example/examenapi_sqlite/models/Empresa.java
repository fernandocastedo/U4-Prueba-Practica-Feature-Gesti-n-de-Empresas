package com.example.examenapi_sqlite.models;
import com.google.gson.annotations.SerializedName;

public class Empresa {

    @SerializedName("id")
    private int id;


    @SerializedName("nombre")
    private String nombre;

    @SerializedName("telefono")
    private int telefono;


    @SerializedName("domicilio")
    private String domicilio;


    @SerializedName("observaciones")
    private String observaciones;

    @SerializedName("contacto")
    private int contacto;

    @SerializedName("abreviatura")
    private String abreviatura;

    public Empresa() {

    }

    public Empresa(int id, String nombre, int telefono, String domicilio, String observaciones, int contacto, String abreviatura) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.domicilio = domicilio;
        this.observaciones = observaciones;
        this.contacto = contacto;
        this.abreviatura = abreviatura;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getTelefono() {
        return telefono;
    }

    public void setTelefono(int telefono) {
        this.telefono = telefono;
    }

    public String getDomicilio() {
        return domicilio;
    }

    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public int getContacto() {
        return contacto;
    }

    public void setContacto(int contacto) {
        this.contacto = contacto;
    }

    public String getAbreviatura() {
        return abreviatura;
    }

    public void setAbreviatura(String abreviatura) {
        this.abreviatura = abreviatura;
    }
}
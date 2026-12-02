package org.example.ayunt_ud2.model.entity;

import java.util.Date;
import java.util.Objects;

public class Instancia {
    private int n_Registro;
    private Date f_Presentada;
    private String asunto;
    private String contenido;

    public Instancia(int n_Registro, Date f_Presentada, String asunto, String contenido) {
        this.n_Registro = n_Registro;
        this.f_Presentada = f_Presentada;
        this.asunto = asunto;
        this.contenido = contenido;
    }

    public int getN_Registro() {
        return n_Registro;
    }

    public void setN_Registro(int n_Registro) {
        this.n_Registro = n_Registro;
    }

    public Date getF_Presentada() {
        return f_Presentada;
    }

    public void setF_Presentada(Date f_Presentada) {
        this.f_Presentada = f_Presentada;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Instancia instancia = (Instancia) o;
        return n_Registro == instancia.n_Registro;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(n_Registro);
    }

    @Override
    public String toString() {
        return "Instancia{" +
                "n_Registro=" + n_Registro +
                ", f_Presentada=" + f_Presentada +
                ", asunto='" + asunto + '\'' +
                ", contenido='" + contenido + '\'' +
                '}';
    }
}

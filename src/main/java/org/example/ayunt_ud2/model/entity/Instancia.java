package org.example.ayunt_ud2.model.entity;

import java.time.LocalDate;
import java.util.Objects;

public class Instancia {
    private int numero_registro;
    private LocalDate f_Presentada;
    private String asunto;
    private String contenido;
    private Usuario usuario;

    public Instancia(int numero_registro ,LocalDate f_Presentada, String asunto, String contenido, Usuario usuario) {
        this.numero_registro =numero_registro;
        this.f_Presentada = f_Presentada;
        this.asunto = asunto;
        this.contenido = contenido;
        this.usuario= usuario;
    }

    public Instancia(LocalDate f_Presentada, String asunto, String contenido, Usuario usuario) {
        this.f_Presentada = f_Presentada;
        this.asunto = asunto;
        this.contenido = contenido;
        this.usuario= usuario;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public int getNumero_registro() {
        return numero_registro;
    }

    public void setNumero_registro(int numero_registro) {
        this.numero_registro = numero_registro;
    }

    public LocalDate getF_Presentada() {
        return f_Presentada;
    }

    public void setF_Presentada(LocalDate f_Presentada) {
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
        return numero_registro == instancia.numero_registro;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(numero_registro);
    }

    @Override
    public String toString() {
        return "Instancia{" +
                "n_Registro=" + numero_registro +
                ", f_Presentada=" + f_Presentada +
                ", asunto='" + asunto + '\'' +
                ", contenido='" + contenido + '\'' +
                '}';
    }
}

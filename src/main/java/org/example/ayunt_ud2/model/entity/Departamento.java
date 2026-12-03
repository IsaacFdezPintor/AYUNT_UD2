package org.example.ayunt_ud2.model.entity;

import java.util.Objects;

public class Departamento {
    private int id;
    private String nombre;
    private String contrasena;

    public Departamento(int id ,String nombre , String contrasena) {
        this.id=id;
        this.nombre = nombre;
        this.contrasena = contrasena;

    }
    public Departamento(String nombre , String contrasena) {
        this.id=id;
        this.nombre = nombre;
        this.contrasena = contrasena;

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

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    @Override
    public String toString() {
        return "Departamento{" +
                "id='" + id + '\'' +
                ", nombre='" + nombre + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Departamento that = (Departamento) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

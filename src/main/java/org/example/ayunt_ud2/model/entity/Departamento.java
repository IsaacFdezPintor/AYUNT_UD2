package org.example.ayunt_ud2.model.entity;

import java.util.Objects;

/**
 * Representa los datos de Departamento y proporciona acceso a sus propiedades.
 */
public class Departamento {
    private int id;
    private String nombre;
    private String contrasena;

    /**
     * Construye una instancia de Departamento con los datos indicados.
     * @param id identificador del departamento
     * @param nombre nombre utilizado en la operación
     * @param contrasena contraseña utilizada en la operación
     */
    public Departamento(int id ,String nombre , String contrasena) {
        this.id=id;
        this.nombre = nombre;
        this.contrasena = contrasena;

    }
    /**
     * Construye una instancia de Departamento con los datos indicados.
     * @param nombre nombre utilizado en la operación
     * @param contrasena contraseña utilizada en la operación
     */
    public Departamento(String nombre , String contrasena) {
        this.id = 0;
        this.nombre = nombre;
        this.contrasena = contrasena;

    }

    /**
     * Obtiene id de la entidad.
     * @return id de la entidad o configuración
     */
    public int getId() {
        return id;
    }

    /**
     * Actualiza id de la entidad.
     * @param id identificador del departamento
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Obtiene nombre de la entidad.
     * @return nombre de la entidad o configuración
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Actualiza nombre de la entidad.
     * @param nombre nombre utilizado en la operación
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene contrasena de la entidad.
     * @return contrasena de la entidad o configuración
     */
    public String getContrasena() {
        return contrasena;
    }

    /**
     * Actualiza contrasena de la entidad.
     * @param contrasena contraseña utilizada en la operación
     */
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    /**
     * Devuelve una representación textual del objeto.
     * @return resultado de la operación descrita
     */
    @Override
    public String toString() {
        return "Departamento{" +
                "id='" + id + '\'' +
                ", nombre='" + nombre + '\'' +
                '}';
    }

    /**
     * Compara la identidad de esta entidad con la de otro objeto.
     * @param o objeto con el que se compara esta entidad
     * @return true si ambos objetos representan la misma entidad; false en otro caso
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Departamento that = (Departamento) o;
        return Objects.equals(id, that.id);
    }

    /**
     * Calcula el código hash a partir de los campos que definen la identidad de la entidad.
     * @return resultado de la operación descrita
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

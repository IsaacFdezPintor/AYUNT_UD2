package org.example.ayunt_ud2.model.entity;

import java.util.Objects;

/**
 * Representa los datos de Usuario y proporciona acceso a sus propiedades.
 */
public class Usuario {
    private String dni;
    private String nombre;
    private String email;
    private String password;

    /**
     * Construye una instancia de Usuario con los datos indicados.
     * @param dni dni utilizado en la operación
     * @param nombre nombre utilizado en la operación
     * @param email email utilizado en la operación
     * @param password contraseña utilizada en la operación
     */
    public Usuario(String dni, String nombre, String email, String password) {
        this.dni = dni;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
    }

    /**
     * Obtiene dni de la entidad.
     * @return dni de la entidad o configuración
     */
    public String getDNI() {
        return dni;
    }

    /**
     * Actualiza dni de la entidad.
     * @param DNI dni utilizado en la operación
     */
    public void setDNI(String DNI) {
        this.dni = DNI;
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
     * Obtiene email de la entidad.
     * @return email de la entidad o configuración
     */
    public String getEmail() {
        return email;
    }

    /**
     * Actualiza email de la entidad.
     * @param email email utilizado en la operación
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Obtiene password de la entidad.
     * @return password de la entidad o configuración
     */
    public String getPassword() {
        return password;
    }

    /**
     * Actualiza password de la entidad.
     * @param password contraseña utilizada en la operación
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Devuelve una representación textual del objeto.
     * @return resultado de la operación descrita
     */
    @Override
    public String toString() {
        return "Usuario{" +
                "DNI='" + dni + '\'' +
                ", nombre='" + nombre + '\'' +
                ", email='" + email + '\'' +
                ", password='" + password + '\'' +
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
        Usuario usuario = (Usuario) o;
        return Objects.equals(dni, usuario.dni) && Objects.equals(email, usuario.email);
    }

    /**
     * Calcula el código hash a partir de los campos que definen la identidad de la entidad.
     * @return resultado de la operación descrita
     */
    @Override
    public int hashCode() {
        return Objects.hash(dni, email);
    }
}

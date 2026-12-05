package org.example.ayunt_ud2.model.entity;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa los datos de Instancia y proporciona acceso a sus propiedades.
 */
public class Instancia {
    private int numero_registro;
    private LocalDate f_Presentada;
    private String asunto;
    private String contenido;
    private Usuario usuario;

    /**
     * Construye una instancia de Instancia con los datos indicados.
     * @param numero_registro número de registro de la solicitud
     * @param f_Presentada fecha asociada a la solicitud; la aprobación puede ser nula
     * @param asunto asunto utilizado en la operación
     * @param contenido contenido utilizado en la operación
     * @param usuario usuario cuyos datos se utilizan en la operación
     */
    public Instancia(int numero_registro ,LocalDate f_Presentada, String asunto, String contenido, Usuario usuario) {
        this.numero_registro =numero_registro;
        this.f_Presentada = f_Presentada;
        this.asunto = asunto;
        this.contenido = contenido;
        this.usuario= usuario;
    }

    /**
     * Construye una instancia de Instancia con los datos indicados.
     * @param f_Presentada fecha asociada a la solicitud; la aprobación puede ser nula
     * @param asunto asunto utilizado en la operación
     * @param contenido contenido utilizado en la operación
     * @param usuario usuario cuyos datos se utilizan en la operación
     */
    public Instancia(LocalDate f_Presentada, String asunto, String contenido, Usuario usuario) {
        this.f_Presentada = f_Presentada;
        this.asunto = asunto;
        this.contenido = contenido;
        this.usuario= usuario;
    }

    /**
     * Obtiene usuario de la entidad.
     * @return usuario de la entidad o configuración
     */
    public Usuario getUsuario() {
        return usuario;
    }

    /**
     * Actualiza usuario de la entidad.
     * @param usuario usuario cuyos datos se utilizan en la operación
     */
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    /**
     * Obtiene numero registro de la entidad.
     * @return numero registro de la entidad o configuración
     */
    public int getNumero_registro() {
        return numero_registro;
    }

    /**
     * Actualiza numero registro de la entidad.
     * @param numero_registro número de registro de la solicitud
     */
    public void setNumero_registro(int numero_registro) {
        this.numero_registro = numero_registro;
    }

    /**
     * Obtiene f presentada de la entidad.
     * @return f presentada de la entidad o configuración
     */
    public LocalDate getF_Presentada() {
        return f_Presentada;
    }

    /**
     * Actualiza f presentada de la entidad.
     * @param f_Presentada fecha asociada a la solicitud; la aprobación puede ser nula
     */
    public void setF_Presentada(LocalDate f_Presentada) {
        this.f_Presentada = f_Presentada;
    }

    /**
     * Obtiene asunto de la entidad.
     * @return asunto de la entidad o configuración
     */
    public String getAsunto() {
        return asunto;
    }

    /**
     * Actualiza asunto de la entidad.
     * @param asunto asunto utilizado en la operación
     */
    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    /**
     * Obtiene contenido de la entidad.
     * @return contenido de la entidad o configuración
     */
    public String getContenido() {
        return contenido;
    }

    /**
     * Actualiza contenido de la entidad.
     * @param contenido contenido utilizado en la operación
     */
    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    /**
     * Compara la identidad de esta entidad con la de otro objeto.
     * @param o objeto con el que se compara esta entidad
     * @return true si ambos objetos representan la misma entidad; false en otro caso
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Instancia instancia = (Instancia) o;
        return numero_registro == instancia.numero_registro;
    }

    /**
     * Calcula el código hash a partir de los campos que definen la identidad de la entidad.
     * @return resultado de la operación descrita
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(numero_registro);
    }

    /**
     * Devuelve una representación textual del objeto.
     * @return resultado de la operación descrita
     */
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

package org.example.ayunt_ud2.model.entity;

import java.util.Objects;
import java.time.LocalDate;

/**
 * Representa los datos de Gestiona y proporciona acceso a sus propiedades.
 */
public class Gestiona {
    private Instancia instancia;
    private Departamento departamento;
    private String estado;
    private String observacion;
    private LocalDate fechaAprobacion;

    /**
     * Construye una instancia de Gestiona con los datos indicados.
     * @param instancia solicitud sobre la que se realiza la operación
     * @param departamento departamento al que se aplica la operación
     * @param estado estado utilizado en la operación
     * @param observacion observacion utilizado en la operación
     */
    public Gestiona(Instancia instancia, Departamento departamento, String estado, String observacion) {
        this.instancia = instancia;
        this.departamento = departamento;
        this.estado = estado;
        this.observacion = observacion;
    }

    /**
     * Construye una instancia de Gestiona con los datos indicados.
     * @param instancia solicitud sobre la que se realiza la operación
     * @param departamento departamento al que se aplica la operación
     * @param estado estado utilizado en la operación
     * @param observacion observacion utilizado en la operación
     * @param fechaAprobacion fecha asociada a la solicitud; la aprobación puede ser nula
     */
    public Gestiona(Instancia instancia, Departamento departamento, String estado, String observacion, LocalDate fechaAprobacion) {
        this.instancia = instancia;
        this.departamento = departamento;
        this.estado = estado;
        this.observacion = observacion;
        this.fechaAprobacion = fechaAprobacion;
    }

    /**
     * Obtiene fecha aprobacion de la entidad.
     * @return fecha aprobacion de la entidad o configuración
     */
    public LocalDate getFechaAprobacion() {
        return fechaAprobacion;
    }

    /**
     * Actualiza fecha aprobacion de la entidad.
     * @param fechaAprobacion fecha asociada a la solicitud; la aprobación puede ser nula
     */
    public void setFechaAprobacion(LocalDate fechaAprobacion) {
        this.fechaAprobacion = fechaAprobacion;
    }

    /**
     * Obtiene instancia de la entidad.
     * @return instancia de la entidad o configuración
     */
    public Instancia getInstancia() {
        return instancia;
    }

    /**
     * Actualiza instancia de la entidad.
     * @param instancia solicitud sobre la que se realiza la operación
     */
    public void setInstancia(Instancia instancia) {
        this.instancia = instancia;
    }

    /**
     * Obtiene departamento de la entidad.
     * @return departamento de la entidad o configuración
     */
    public Departamento getDepartamento() {
        return departamento;
    }

    /**
     * Actualiza departamento de la entidad.
     * @param departamento departamento al que se aplica la operación
     */
    public void setDepartamento(Departamento departamento) {
        this.departamento = departamento;
    }

    /**
     * Obtiene estado de la entidad.
     * @return estado de la entidad o configuración
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Actualiza estado de la entidad.
     * @param estado estado utilizado en la operación
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Obtiene observacion de la entidad.
     * @return observacion de la entidad o configuración
     */
    public String getObservacion() {
        return observacion;
    }

    /**
     * Actualiza observacion de la entidad.
     * @param observacion observacion utilizado en la operación
     */
    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    /**
     * Devuelve una representación textual del objeto.
     * @return resultado de la operación descrita
     */
    @Override
    public String toString() {
        return "Gestiona{" +
                "instancia=" + instancia +
                ", departamento=" + departamento +
                ", estado='" + estado + '\'' +
                ", observacion='" + observacion + '\'' +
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
        Gestiona gestiona = (Gestiona) o;
        return Objects.equals(instancia, gestiona.instancia) && Objects.equals(departamento, gestiona.departamento);
    }

    /**
     * Calcula el código hash a partir de los campos que definen la identidad de la entidad.
     * @return resultado de la operación descrita
     */
    @Override
    public int hashCode() {
        return Objects.hash(instancia, departamento);
    }
}

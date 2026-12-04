package org.example.ayunt_ud2.model.entity;

import java.util.Objects;
import java.time.LocalDate;

public class Gestiona {
    private Instancia instancia;
    private Departamento departamento;
    private String estado;
    private String observacion;
    private LocalDate fechaAprobacion;

    public Gestiona(Instancia instancia, Departamento departamento, String estado, String observacion) {
        this.instancia = instancia;
        this.departamento = departamento;
        this.estado = estado;
        this.observacion = observacion;
    }

    public Gestiona(Instancia instancia, Departamento departamento, String estado, String observacion, LocalDate fechaAprobacion) {
        this.instancia = instancia;
        this.departamento = departamento;
        this.estado = estado;
        this.observacion = observacion;
        this.fechaAprobacion = fechaAprobacion;
    }

    public LocalDate getFechaAprobacion() {
        return fechaAprobacion;
    }

    public void setFechaAprobacion(LocalDate fechaAprobacion) {
        this.fechaAprobacion = fechaAprobacion;
    }

    public Instancia getInstancia() {
        return instancia;
    }

    public void setInstancia(Instancia instancia) {
        this.instancia = instancia;
    }

    public Departamento getDepartamento() {
        return departamento;
    }

    public void setDepartamento(Departamento departamento) {
        this.departamento = departamento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    @Override
    public String toString() {
        return "Gestiona{" +
                "instancia=" + instancia +
                ", departamento=" + departamento +
                ", estado='" + estado + '\'' +
                ", observacion='" + observacion + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Gestiona gestiona = (Gestiona) o;
        return Objects.equals(instancia, gestiona.instancia) && Objects.equals(departamento, gestiona.departamento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(instancia, departamento);
    }
}

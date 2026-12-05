package org.example.ayunt_ud2.model.entity;

public enum Estado {
    APROBADO,
    REVISANDO,
    PENDIENTE,
    CANCELADA;

    public String getName() {
        return name();
    }
}
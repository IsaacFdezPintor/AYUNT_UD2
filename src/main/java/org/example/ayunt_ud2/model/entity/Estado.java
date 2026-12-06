package org.example.ayunt_ud2.model.entity;

/**
 * Estados admitidos para la gestión de una solicitud por un departamento.
 */
public enum Estado {
    APROBADO,
    REVISANDO,
    PENDIENTE,
    CANCELADA;

    /**
     * Devuelve el nombre textual del estado.
     * @return nombre del estado tal como se almacena en la columna SQL estado
     */
    public String getName() {
        return name();
    }
}
package org.example.ayunt_ud2.model.entity;

/**
 * Estados admitidos para la gestión de una solicitud por un departamento.
 */
public enum Estado {
    /** Solicitud aprobada por el departamento. */
    APROBADO,
    /** Solicitud que el departamento está revisando. */
    REVISANDO,
    /** Solicitud pendiente de revisión. */
    PENDIENTE,
    /** Gestión de la solicitud cancelada. */
    CANCELADA;

    /**
     * Devuelve el nombre textual del estado.
     * @return nombre del estado tal como se almacena en la columna SQL estado
     */
    public String getName() {
        return name();
    }
}
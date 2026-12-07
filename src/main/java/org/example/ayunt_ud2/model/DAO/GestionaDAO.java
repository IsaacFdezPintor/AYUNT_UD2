package org.example.ayunt_ud2.model.DAO;

import org.example.ayunt_ud2.model.connection.ConnectionBD;
import org.example.ayunt_ud2.model.entity.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.List;
import java.util.ArrayList;

/**
 * Gestiona la persistencia y las consultas de Gestiona mediante JDBC.
 */
public class GestionaDAO {
    private static final String SQL_SELECT_POR_DEPARTAMENTO = "SELECT i.*, g.* "
            + "FROM Gestiona g INNER JOIN Instancia i "
            + "ON i.numero_registro = g.numero_registro "
            + "WHERE g.id_departamento = ? "
            + "ORDER BY i.fecha_presentacion DESC, i.numero_registro DESC";

    private static final String SQL_GET_POR_NUMERO_REGISTRO = "SELECT g.*, d.* "
            + "FROM Gestiona g "
            + "INNER JOIN Departamento d ON d.id = g.id_departamento "
            + "WHERE g.numero_registro = ? "
            + "ORDER BY g.id_departamento";

    private static final String SQL_INSERT_ASIGNACION = "INSERT INTO Gestiona (id_departamento, numero_registro) VALUES (?, ?)";

    private static final String SQL_UPDATE_ESTADO = "UPDATE Gestiona SET estado = ?, observacion = ?, fecha_aprobacion = ? "
            + "WHERE id_departamento = ? AND numero_registro = ?";
    private static final String SQL_DELETE_ASIGNACIONES = "DELETE FROM Gestiona WHERE numero_registro = ?";

    /**
     * Consulta las asignaciones del departamento con dos JOIN: Gestiona, Instancia y Usuario; ordena por fecha y registro descendentes.
     *
     * @param departamento departamento al que se aplica la operación
     * @return registros encontrados; una lista vacía si no hay resultados
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public List<Gestiona> getPorDepartamento(Departamento departamento) throws SQLException {
        List<Gestiona> resultado = new ArrayList<>();
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_SELECT_POR_DEPARTAMENTO)) {
                ps.setInt(1, departamento.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                            Usuario usuario = new Usuario(
                                    rs.getString("dni_usuario"),
                                    null,
                                    null,
                                    null);
                            Instancia instancia = new Instancia(
                                    rs.getInt("numero_registro"),
                                    rs.getDate("fecha_presentacion").toLocalDate(),
                                    rs.getString("asunto"),
                                    rs.getString("contenido"), usuario);

                            Gestiona gestion = new Gestiona(instancia, departamento,
                                    rs.getString("estado"),
                                    rs.getString("observacion"));
                            Date fecha = rs.getDate("fecha_aprobacion");
                            gestion.setFechaAprobacion(fecha == null ? null : fecha.toLocalDate());
                        resultado.add(gestion);
                    }
                }
            }
        }
        return resultado;
    }

    /**
     * Guarda todas las asignaciones de una solicitud en una transacción; si alguna falla, deshace las anteriores.
     *
     * @param instancia     solicitud sobre la que se realiza la operación
     * @param departamentos departamentos a los que se asignará la solicitud; no debe ser una lista vacía
     * @return true si se guardan todas las asignaciones; false si la lista está vacía o no se completa la inserción
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public boolean asignarDepartamentos(Instancia instancia, List<Departamento> departamentos) throws SQLException {
        if (departamentos == null || departamentos.isEmpty()) return false;
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);
            try {
                asignarDepartamentos(conn, instancia, departamentos);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
        return true;
    }

    /** Inserta todas las asignaciones usando la transacción del llamador. */
    void asignarDepartamentos(Connection conn, Instancia instancia, List<Departamento> departamentos) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_ASIGNACION)) {
            ps.setInt(2, instancia.getNumero_registro());
            for (Departamento departamento : departamentos) {
                ps.setInt(1, departamento.getId());
                if (ps.executeUpdate() != 1) throw new SQLException("No se pudo guardar la asignación.");
            }
        }
    }

    /**
     * Consulta los departamentos y los datos de gestión asociados al registro de la solicitud.
     *
     * @param instancia solicitud sobre la que se realiza la operación
     * @return registros encontrados; una lista vacía si no hay resultados
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public List<Gestiona> getPorNumeroRegistro(Instancia instancia) throws SQLException {

        List<Gestiona> resultado = new ArrayList<>();
        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_GET_POR_NUMERO_REGISTRO)) {
            ps.setInt(1, instancia.getNumero_registro());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Departamento departamento = new Departamento(
                            rs.getInt("id_departamento"),
                            rs.getString("nombre"),
                            rs.getString("contrasena_hash")
                    );

                    Date fecha = rs.getDate("fecha_aprobacion");
                    resultado.add(new Gestiona(instancia, departamento, rs.getString("estado"), rs.getString("observacion"),
                            fecha == null ? null : fecha.toLocalDate()));
                }
            }
        }

        return resultado;
    }



    /**
     * Consulta las asignaciones que tienen el estado indicado.
     * @param estado estado que deben tener las asignaciones
     * @return asignaciones encontradas; una lista vacía si no hay coincidencias
     * @throws SQLException si falla la consulta a la base de datos
     */
    public List<Gestiona> getPorEstado(Estado estado) throws SQLException {
        List<Gestiona> resultado = new ArrayList<>();
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }
            String sql = "SELECT i.*, g.* FROM Gestiona g INNER JOIN Instancia i "
                    + "ON i.numero_registro = g.numero_registro WHERE g.estado = ? "
                    + "ORDER BY i.fecha_presentacion DESC, i.numero_registro DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, estado.getName());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                    Usuario usuario = new Usuario(
                            rs.getString("dni_usuario"),
                            null,
                            null,
                            null);

                    Instancia instancia = new Instancia(
                            rs.getInt("numero_registro"),
                            rs.getDate("fecha_presentacion").toLocalDate(),
                            rs.getString("asunto"),
                            rs.getString("contenido"), usuario);

                    Departamento departamento = new Departamento(
                            rs.getInt("id_departamento"),
                            null,
                            null
                    );

                    Gestiona gestion = new Gestiona(instancia, departamento,
                            rs.getString("estado"),
                            rs.getString("observacion"));
                    Date fecha = rs.getDate("fecha_aprobacion");
                    gestion.setFechaAprobacion(fecha == null ? null : fecha.toLocalDate());

                    resultado.add(gestion);
                    }
                    }
                }
            }
        return resultado;
    }

    /**
     * Guarda el estado, la observación y la fecha de aprobación de la asignación indicada.
     *
     * @param gestion asignación con el estado, la observación y la fecha que se guardarán
     * @return true si se actualiza la asignación indicada; false si no existe una fila coincidente
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public boolean actualizarEstado(Gestiona gestion) throws SQLException {
        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_ESTADO)) {
            ps.setString(1, gestion.getEstado());
            ps.setString(2, gestion.getObservacion());
            if (gestion.getFechaAprobacion() == null) {
                ps.setDate(3, null);
            } else {
                ps.setDate(3, Date.valueOf(gestion.getFechaAprobacion()));
            }
            ps.setInt(4, gestion.getDepartamento().getId());
            ps.setInt(5, gestion.getInstancia().getNumero_registro());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Elimina la Asignación
     *
     * @param instancia solicitud sobre la que se realiza la operación
     * @return true si la operación se completa; false si no se realiza
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public boolean eliminarAsignacion(Instancia instancia) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return false;
        }

            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_ASIGNACIONES)) {
                ps.setInt(1, instancia.getNumero_registro());

                if (ps.executeUpdate() == 0) {
                    return false;
                }
            }
        return true;
    }
}

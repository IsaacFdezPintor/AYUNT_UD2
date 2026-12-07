package org.example.ayunt_ud2.model.DAO;

import org.example.ayunt_ud2.model.connection.ConnectionBD;
import org.example.ayunt_ud2.model.entity.Estado;
import org.example.ayunt_ud2.model.entity.Instancia;
import org.example.ayunt_ud2.model.entity.Usuario;
import org.example.ayunt_ud2.model.entity.Departamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona la persistencia y las consultas de Instancia mediante JDBC.
 */
public class InstanciaDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM Instancia";
        private static final String SQL_INSERT = "INSERT INTO Instancia (fecha_presentacion,asunto,contenido,dni_usuario) VALUES (?, ?, ? , ? )";
    private static final String SQL_GET_POR_DNI_USUARIO = "SELECT numero_registro, fecha_presentacion, asunto, contenido, dni_usuario " +
                                                            "FROM Instancia " +
                                                            "WHERE dni_usuario = ? " +
                                                            "ORDER BY fecha_presentacion DESC";

    private static final String SQL_GET_POR_DNI_Y_DEPARTAMENTO = "SELECT DISTINCT i.* " +
                                                                    "FROM Instancia AS i " +
                                                                    "INNER JOIN Gestiona AS g " +
                                                                    "ON i.numero_registro = g.numero_registro " +
                                                                    "WHERE i.dni_usuario = ? AND g.id_departamento = ? " +
                                                                    "ORDER BY i.fecha_presentacion DESC";

    private static final String SQL_DELETE = "DELETE FROM Instancia WHERE numero_registro = ?";

    private static final String SQL_GET_POR_DNI_Y_ESTADO = "SELECT DISTINCT i.* "
                                                                + "FROM Instancia i "
                                                                + "INNER JOIN Gestiona g ON i.numero_registro = g.numero_registro "
                                                                + "WHERE i.dni_usuario = ? AND g.estado = ?";
    /**
     * Consulta todos los registros de la tabla gestionada por este DAO.
     * @return registros encontrados; una lista vacía si no hay resultados
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public List<Instancia> getAll() throws SQLException {
        List<Instancia> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Usuario usuario = new Usuario(
                            rs.getString("dni_usuario"),
                            null,
                            null,
                            null
                    );

                    Instancia instancia = new Instancia(
                            rs.getInt("numero_registro"),
                            rs.getDate("fecha_presentacion").toLocalDate(),
                            rs.getString("asunto"),
                            rs.getString("contenido"),
                            usuario
                    );
                    resultado.add(instancia);
                }
            }
        }

        return resultado;
    }

    /**
     * Registra una solicitud y asigna al objeto su número de registro; deshace la inserción si no puede obtenerlo.
     * @param instancia solicitud sobre la que se realiza la operación
     * @return true si la operación se completa; false si no se realiza
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public boolean save(Instancia instancia) throws SQLException {
        return guardar(instancia, null);
    }

    /** Guarda la solicitud y todas sus asignaciones en una única transacción. */
    public boolean saveConDepartamentos(Instancia instancia, List<Departamento> departamentos) throws SQLException {
        if (departamentos == null || departamentos.isEmpty()) {
            return false;
        }
        return guardar(instancia, departamentos);
    }

    private boolean guardar(Instancia instancia, List<Departamento> departamentos) throws SQLException {
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);
            int registroAnterior = instancia.getNumero_registro();
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, Date.valueOf(instancia.getF_Presentada()));
                ps.setString(2, instancia.getAsunto());
                ps.setString(3, instancia.getContenido());
                ps.setString(4, instancia.getUsuario().getDNI());

                if (ps.executeUpdate() != 1) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (!claves.next()) {
                        throw new SQLException("No se obtuvo el número de registro.");
                    }
                    instancia.setNumero_registro(claves.getInt(1));
                }
                if (departamentos != null) {
                    new GestionaDAO().asignarDepartamentos(conn, instancia, departamentos);
                }
                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                instancia.setNumero_registro(registroAnterior);
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    /**
     * Consulta las solicitudes presentadas por el usuario indicado.
     * @param usuario usuario cuyos datos se utilizan en la operación
     * @return registros encontrados; una lista vacía si no hay resultados
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public List<Instancia> getPorDniUsuario(Usuario usuario) throws SQLException {

        List<Instancia> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_POR_DNI_USUARIO)) {
                ps.setString(1, usuario.getDNI());

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Usuario usuarioNuevo = new Usuario(
                                rs.getString("dni_usuario"),
                                null,
                                null,
                                null
                        );

                        Instancia instancia = new Instancia(
                                rs.getInt("numero_registro"),
                                rs.getDate("fecha_presentacion").toLocalDate(),
                                rs.getString("asunto"),
                                rs.getString("contenido"),
                                usuarioNuevo
                        );

                        resultado.add(instancia);
                    }
                }
            }
        }

        return resultado;
    }

    /**
     * Consulta las solicitudes del usuario asignadas al departamento indicado.
     * @param usuario usuario cuyos datos se utilizan en la operación
     * @param departamento departamento al que deben estar asignadas las solicitudes
     * @return registros encontrados; una lista vacía si no hay resultados
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public List<Instancia> getPorDniUsuarioYDepartamento(Usuario usuario, Departamento departamento) throws SQLException {
        List<Instancia> resultado = new ArrayList<>();
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_POR_DNI_Y_DEPARTAMENTO)) {
                ps.setString(1, usuario.getDNI());
                ps.setInt(2, departamento.getId());

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Usuario usuarioNuevo = new Usuario(
                                rs.getString("dni_usuario"),
                                null,
                                null,
                                null
                        );

                        Instancia instancia = new Instancia(
                                rs.getInt("numero_registro"),
                                rs.getDate("fecha_presentacion").toLocalDate(),
                                rs.getString("asunto"),
                                rs.getString("contenido"),
                                usuarioNuevo
                        );

                        resultado.add(instancia);
                    }
                }
            }
        }
        return resultado;
    }

    /**
     * Elimina la instancia
     * @param instancia solicitud sobre la que se realiza la operación
     * @return true si la operación se completa; false si no se realiza
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public boolean eliminar(Instancia instancia) throws SQLException {
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);
            try (PreparedStatement asignaciones = conn.prepareStatement("DELETE FROM Gestiona WHERE numero_registro = ?");
                 PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
                asignaciones.setInt(1, instancia.getNumero_registro());
                asignaciones.executeUpdate();
                ps.setInt(1, instancia.getNumero_registro());

                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }


    /**
     * Consulta solicitudes por usuario y estado, limitándolas al departamento si se indica.
     * @param usuario usuario cuyos datos se utilizan en la operación
     * @param estado estado por el que se filtra; null permite consultar sin restringir el estado
     * @return registros encontrados; una lista vacía si no hay resultados
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public List<Instancia> getPorDniUsuarioYEstado(Usuario usuario, Estado estado)
            throws SQLException {
        return getPorDniUsuarioYEstado(usuario, estado, null);
    }

    public List<Instancia> getPorDniUsuarioYEstado(Usuario usuario, Estado estado, Departamento departamento)
            throws SQLException {

        if (estado == null) {
            return departamento == null ? getPorDniUsuario(usuario)
                    : getPorDniUsuarioYDepartamento(usuario, departamento);
        }

        List<Instancia> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            String sql = SQL_GET_POR_DNI_Y_ESTADO
                    + (departamento == null ? "" : " AND g.id_departamento = ?")
                    + " ORDER BY i.fecha_presentacion DESC, i.numero_registro DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, usuario.getDNI());
                ps.setString(2, estado.name());
                if (departamento != null) {
                    ps.setInt(3, departamento.getId());
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Usuario usuarioNuevo = new Usuario(
                                rs.getString("dni_usuario"),
                                null,
                                null,
                                null
                        );

                        Instancia instancia = new Instancia(
                                rs.getInt("numero_registro"),
                                rs.getDate("fecha_presentacion").toLocalDate(),
                                rs.getString("asunto"),
                                rs.getString("contenido"),
                                usuarioNuevo
                        );

                        resultado.add(instancia);
                    }
                }
            }
        }
        return resultado;
    }
}

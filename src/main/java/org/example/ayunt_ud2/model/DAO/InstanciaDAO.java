package org.example.ayunt_ud2.model.DAO;

import org.example.ayunt_ud2.model.connection.ConnectionBD;
import org.example.ayunt_ud2.model.entity.Estado;
import org.example.ayunt_ud2.model.entity.Instancia;
import org.example.ayunt_ud2.model.entity.Usuario;
import org.example.ayunt_ud2.model.entity.Departamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Gestiona la consulta y el guardado de instancias en la base de datos.
public class InstanciaDAO {

    // SELECT * obtiene todas las columnas de Instancia.
    private static final String SQL_GET_ALL = "SELECT * FROM Instancia";

    // Inserta una Instancia completa
    private static final String SQL_INSERT = "INSERT INTO Instancia (fecha_presentacion,asunto,contenido,dni_usuario) VALUES (?, ?, ? , ? )";

    // Selecciona las instancias creadas por usuario. WHERE filtra por el DNI indicado y ORDER BY ordena de la fecha más reciente a la más antigua.
    private static final String SQL_GET_POR_DNI_USUARIO = "SELECT numero_registro, fecha_presentacion, asunto, contenido, dni_usuario " +
                                                            "FROM Instancia " +
                                                            "WHERE dni_usuario = ? " +
                                                            "ORDER BY fecha_presentacion DESC";

    // Selecciona todos los datos de una instancia (No repetidos), de un usuario y departamento especifico. Ademas cuenta el nº departamentos que tiene asignado
    private static final String SQL_GET_POR_DNI_Y_DEPARTAMENTO = "SELECT DISTINCT i.* " +
                                                                    "FROM Instancia AS i " +
                                                                    "INNER JOIN Gestiona AS g " +
                                                                    "ON i.numero_registro = g.numero_registro " +
                                                                    "WHERE i.dni_usuario = ? AND g.id_departamento = ? " +
                                                                    "ORDER BY i.fecha_presentacion DESC";
    // Eliminar una instancia
    private static final String SQL_DELETE_ASIGNACIONES = "DELETE FROM Gestiona WHERE numero_registro = ?";

    private static final String SQL_DELETE = "DELETE FROM Instancia WHERE numero_registro = ?";

    private static final String SQL_GET_POR_DNI_Y_ESTADO = """
            SELECT DISTINCT i.*
            FROM Instancia i
            INNER JOIN Gestiona g ON i.numero_registro = g.numero_registro
            WHERE i.dni_usuario = ? AND g.estado = ?
            """;

    // Obtiene todas las instancias guardadas.Si falla devuelve lista vacía si no devuelve una lista de Instancia
    public List<Instancia> getAll() throws SQLException {
        List<Instancia> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            // Ejecuta el SELECT y recoge las filas en un ResultSet.
            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
                 ResultSet rs = ps.executeQuery()) {

                // Recorre las filas y crea una Instancia por cada una.
                // Del usuario solo se recoge el DNI que figura en la instancia.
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

    // Inserta la instancía que enviamos y le asigna el id que le ha asignado SQL
    public boolean save(Instancia instancia) throws SQLException {
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, Date.valueOf(instancia.getF_Presentada()));
                ps.setString(2, instancia.getAsunto());
                ps.setString(3, instancia.getContenido());
                ps.setString(4, instancia.getUsuario().getDNI());

                // Comprueba que se haya insertado una fila.
                if (ps.executeUpdate() != 1) {
                    return false;
                }

                // Guarda en el objeto el número de registro generado.
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (!claves.next()) {
                        System.out.println("No se obtuvo el número de registro.");
                    }
                    instancia.setNumero_registro(claves.getInt(1));
                    return true;
                }
            }
        }
    }

    // Consulta las instancias presentadas por el usuario con ese DNI.
    public List<Instancia> getPorDniUsuario(Usuario usuario) throws SQLException {

        List<Instancia> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_POR_DNI_USUARIO)) {
                // Rellena el parámetro del WHERE con el DNI recibido.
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

    // Consulta las instancias de un usuario que están asignadas al departamento indicado.
    public List<Instancia> getPorDniUsuarioYDepartamento(Usuario usuario, Departamento departamento) throws SQLException {

        List<Instancia> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_POR_DNI_Y_DEPARTAMENTO)) {

                // Rellena los parámetros del WHERE con el DNI y el identificador del departamento.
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

    //Elimina un instancia
    public boolean eliminar(Instancia instancia) throws SQLException {
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);
            try (PreparedStatement asignaciones = conn.prepareStatement(SQL_DELETE_ASIGNACIONES);
                 PreparedStatement registro = conn.prepareStatement(SQL_DELETE)) {
                int numeroRegistro = instancia.getNumero_registro();
                asignaciones.setInt(1, numeroRegistro);
                asignaciones.executeUpdate();
                registro.setInt(1, numeroRegistro);
                if (registro.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Instancia> getporDNIUsuarioyEstado(Usuario usuario, Estado estado) throws SQLException {
        return getPorDniUsuarioYEstado(usuario, estado, null);
    }

    public List<Instancia> getPorDniUsuarioYEstado(Usuario usuario, Estado estado, Departamento departamento)
            throws SQLException {
        String sql = SQL_GET_POR_DNI_Y_ESTADO
                + (departamento == null ? "" : "AND g.id_departamento = ? ")
                + "ORDER BY i.fecha_presentacion DESC";

        List<Instancia> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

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

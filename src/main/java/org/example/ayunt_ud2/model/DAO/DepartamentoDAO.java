package org.example.ayunt_ud2.model.DAO;

import org.example.ayunt_ud2.model.connection.ConnectionBD;
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.utils.ContrasenaHash;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona la persistencia y las consultas de Departamento mediante JDBC.
 */
public class DepartamentoDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM Departamento";
    private static final String SQL_INSERT = "INSERT INTO Departamento (nombre,contrasena_hash) VALUES (?, ?)";
    private static final String SQL_UPDATE = "UPDATE Departamento SET nombre = ?, contrasena_hash = ? WHERE id = ?";
    private static final String SQL_UPDATE_NOMBRE = "UPDATE Departamento SET nombre = ? WHERE id = ?";
    private static final String SQL_NOMBRE_OCUPADO = "SELECT id FROM Departamento WHERE LOWER(nombre) = LOWER(?) AND id <> ?";
    private static final String SQL_DELETE = "DELETE FROM Departamento WHERE id = ?";
    private static final String SQL_BLOQUEAR = "SELECT id FROM Departamento WHERE id = ? FOR UPDATE";
    private static final String SQL_ESTADOS = "SELECT estado FROM Gestiona WHERE id_departamento = ? FOR UPDATE";
    private static final String SQL_DELETE_APROBADAS = "DELETE FROM Gestiona WHERE id_departamento = ? AND estado = 'APROBADO'";

    private ContrasenaHash PasswordUtil;

    /** Comprueba la contraseña frente al hash actual de la base de datos. */
    public boolean coincideContrasena(int id, String contrasena) throws SQLException {
        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT contrasena_hash FROM Departamento WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("El departamento ya no existe.");
                }
                return ContrasenaHash.verificar(contrasena, rs.getString("contrasena_hash"));
            }
        }
    }

    /**
     * Consulta todos los registros de la tabla gestionada por este DAO.
     * @return registros encontrados; una lista vacía si no hay resultados
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public List<Departamento> getAll() throws SQLException {
        List<Departamento> resultado = new ArrayList<>();
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Departamento departamento = new Departamento(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("contrasena_hash")
                    );
                    resultado.add(departamento);
                }
            }
        }
        return resultado;
    }

    /**
     * Inserta una entidad en la base de datos; las credenciales se guardan mediante hash.
     * @param departamento departamento al que se aplica la operación
     * @return true si la operación se completa; false si no se realiza
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public boolean save (Departamento departamento) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return false;
        }

        String hash = ContrasenaHash.hash(departamento.getContrasena());
        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, departamento.getNombre());
            ps.setString(2, hash);
            if (ps.executeUpdate() == 0){
                conn.rollback();
                return false;
            }
            int id;
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("No se obtuvo el identificador del departamento.");
                id = claves.getInt(1);
            }
            conn.commit();
            departamento.setId(id);
            departamento.setContrasena(hash);
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            throw e;
        }
        return true;
    }

    /**
     * Actualiza el nombre del departamento y, si se proporciona, calcula el hash de su nueva contraseña.
     * @param departamento departamento al que se aplica la operación
     * @return true si la operación se completa; false si no se realiza
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public boolean update(Departamento departamento) throws SQLException {
        boolean cambiarContrasena = departamento.getContrasena() != null;
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            try (PreparedStatement comprobar = conn.prepareStatement(SQL_NOMBRE_OCUPADO)) {
                comprobar.setString(1, departamento.getNombre());
                comprobar.setInt(2, departamento.getId());
                try (ResultSet rs = comprobar.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException("Ya existe un departamento con ese nombre.", "23505");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(cambiarContrasena ? SQL_UPDATE : SQL_UPDATE_NOMBRE)) {
                ps.setString(1, departamento.getNombre());
                if (cambiarContrasena) {
                    ps.setString(2, ContrasenaHash.hash(departamento.getContrasena()));
                    ps.setInt(3, departamento.getId());
                } else {
                    ps.setInt(2, departamento.getId());
                }
                return ps.executeUpdate() > 0;
            }
        }
    }

    /**
     * Elimina el departamento si todas sus asignaciones están aprobadas o no tiene ninguna.
     * Borra sus asignaciones aprobadas y conserva las instancias, dentro de la misma transacción.
     * @param id identificador del departamento
     * @return true si la operación se completa; false si no se realiza
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public boolean delete(int id) throws SQLException {
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);
            try (PreparedStatement bloquear = conn.prepareStatement(SQL_BLOQUEAR);
                 PreparedStatement estados = conn.prepareStatement(SQL_ESTADOS);
                 PreparedStatement asignaciones = conn.prepareStatement(SQL_DELETE_APROBADAS);
                 PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
                bloquear.setInt(1, id);
                try (ResultSet rs = bloquear.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                }
                estados.setInt(1, id);
                try (ResultSet rs = estados.executeQuery()) {
                    while (rs.next()) {
                        if (!"APROBADO".equals(rs.getString("estado"))) {
                            conn.rollback();
                            return false;
                        }
                    }
                }
                asignaciones.setInt(1, id);
                asignaciones.executeUpdate();
                ps.setInt(1, id);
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
}

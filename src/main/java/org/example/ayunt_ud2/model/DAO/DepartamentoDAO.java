package org.example.ayunt_ud2.model.DAO;

import org.example.ayunt_ud2.model.connection.ConnectionBD;
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.utils.ContrasenaHash;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona la persistencia y las consultas de Departamento mediante JDBC.
 */
public class DepartamentoDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM Departamento";
    private static final String SQL_INSERT = "INSERT INTO Departamento (nombre,contrasena_hash) VALUES (?, ?)";
    private static final String SQL_UPDATE = "UPDATE Departamento SET nombre = ?, contrasena_hash = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM Departamento WHERE id = ?";

    private ContrasenaHash PasswordUtil;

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

        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, departamento.getNombre());
            ps.setString(2, PasswordUtil.hash(departamento.getContrasena()));
            if (ps.executeUpdate() == 0){
                return false;
            }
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

            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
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
     * Elimina el departamento y sus asignaciones en una transacción, conservando las solicitudes.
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
            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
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
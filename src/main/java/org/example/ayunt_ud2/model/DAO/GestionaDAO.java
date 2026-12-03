package org.example.ayunt_ud2.model.DAO;

import org.example.ayunt_ud2.model.connection.ConnectionBD;
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.model.entity.Gestiona;
import org.example.ayunt_ud2.model.entity.Instancia;
import org.example.ayunt_ud2.model.entity.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GestionaDAO {

    private static final String SQL_GET_POR_DNI_USUARIO = "SELECT i.*, g.estado, g.observacion, " +
                                                            "d.id AS id_departamento, d.nombre AS nombre_departamento " +
                                                            "FROM Instancia AS i " +
                                                            "INNER JOIN Gestiona AS g " +
                                                            "ON i.numero_registro = g.numero_registro " +
                                                            "INNER JOIN Departamento AS d " +
                                                            "ON g.id_departamento = d.id " +
                                                            "WHERE i.dni_usuario = ? " +
                                                            "ORDER BY i.fecha_presentacion DESC";
    private static final String SQL_INSERT_ASIGNACION = "INSERT INTO Gestiona (id_departamento, numero_registro) VALUES (?, ?)";

    public List<Gestiona> getPorDniUsuario(String dniUsuario) throws SQLException {
        List<Gestiona> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_POR_DNI_USUARIO)) {
                ps.setString(1, dniUsuario);

                try (ResultSet rs = ps.executeQuery()) {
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

                        Departamento departamento = new Departamento(
                                rs.getInt("id_departamento"),
                                rs.getString("nombre_departamento"),
                                rs.getString("contraseña_hash")
                        );

                        Gestiona gestiona = new Gestiona(
                                instancia,
                                departamento,
                                rs.getString("estado"),
                                rs.getString("observacion")
                        );

                        resultado.add(gestiona);
                    }
                }
            }
        }

        return resultado;
    }

    public boolean asignarDepartamentos(int numeroRegistro, List<Departamento> departamentos) throws SQLException {

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            boolean autoCommitAnterior = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_ASIGNACION)) {
                for (Departamento departamento : departamentos) {
                    ps.setInt(1, departamento.getId());
                    ps.setInt(2, numeroRegistro);
                    ps.addBatch();
                }

                ps.executeBatch();
                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(autoCommitAnterior);
            }
        }
    }
}
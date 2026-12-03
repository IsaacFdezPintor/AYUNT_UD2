package org.example.ayunt_ud2.model.DAO;

import org.example.ayunt_ud2.model.connection.ConnectionBD;
import org.example.ayunt_ud2.model.entity.Instancia;
import org.example.ayunt_ud2.model.entity.Usuario;
import org.example.ayunt_ud2.utils.ContrasenaHash;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InstanciaDAO {

    private static final String SQL_GET_ALL = "SELECT * FROM Instancia";
    private static final String SQL_INSERT = "INSERT INTO Instancia (fecha_presentacion,asunto,contenido,dni_usuario) VALUES (?, ?, ? , ? )";
    private static final String SQL_GET_ID_USUARIO = "SELECT i.*, g.estado, g.observacion, d.nombre AS departamento " +
                                                    "FROM Instancia AS i " +
                                                    "INNER JOIN Gestiona AS g ON i.numero_registro = g.numero_registro " +
                                                    "INNER JOIN Departamento AS d ON g.id_departamento = d.id " +
                                                    "WHERE i.dni_usuario = ? ORDER BY i.fecha_presentacion DESC";
    private ContrasenaHash PasswordUtil;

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

    public boolean save(Instancia instancia) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return false;
        }

        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setDate(1, Date.valueOf(instancia.getF_Presentada()));
            ps.setString(2, instancia.getAsunto());
            ps.setString(3, instancia.getContenido());
            ps.setString(4, instancia.getUsuario().getDNI());

            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

}
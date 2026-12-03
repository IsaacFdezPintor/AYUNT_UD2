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

public class DepartamentoDAO {

    private static final String SQL_GET_ALL = "SELECT * FROM Departamento";
    private static final String SQL_INSERT = "INSERT INTO Departamento (nombre,contrasena_hash) VALUES (?, ?)";
    private ContrasenaHash PasswordUtil;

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
   public boolean save (Departamento u) throws SQLException {
        Connection conn = ConnectionBD.getConnection();

        if (conn == null) {
            return false;
        }

        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, PasswordUtil.hash(u.getContrasena()));

            if (ps.executeUpdate() == 0){
                return false;
            }
        }
        return true;
    }
}
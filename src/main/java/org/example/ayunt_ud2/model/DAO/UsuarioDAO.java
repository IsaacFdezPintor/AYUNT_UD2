package org.example.ayunt_ud2.model.DAO;

import org.example.ayunt_ud2.model.connection.ConnectionBD;
import org.example.ayunt_ud2.model.entity.Usuario;
import org.example.ayunt_ud2.utils.ContrasenaHash;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    private static final String SQL_GET_ALL = "SELECT * FROM Usuario";
    private static final String SQL_INSERT = "INSERT INTO Usuario (dni, nombre, email, contrasena_hash) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE_PERFIL = "UPDATE Usuario SET nombre = ?, email = ? WHERE dni = ?";
    private ContrasenaHash PasswordUtil;

    public List<Usuario> getAll() throws SQLException {
        List<Usuario> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Usuario usuario = new Usuario(
                            rs.getString("dni"),
                            rs.getString("nombre"),
                            rs.getString("email"),
                            rs.getString("contrasena_hash")
                    );
                    resultado.add(usuario);
                }
            }
        }

        return resultado;
    }

    public boolean save(Usuario u) throws SQLException {
        Connection conn = ConnectionBD.getConnection();

        if (conn == null) {
            return false;
        }

        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, u.getDNI());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getEmail());
            ps.setString(4, PasswordUtil.hash(u.getPassword()));

            if ( ps.executeUpdate() == 0){
                return false;
            }
        }
        return true;
    }

    public boolean actualizarPerfil(String dni, String nombre, String email) throws SQLException {

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_PERFIL)) {
                ps.setString(1, nombre);
                ps.setString(2, email);
                ps.setString(3, dni);

                if (ps.executeUpdate() == 0) {
                    return false;
                }
            }
        }
        return true;
    }
}
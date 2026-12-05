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

/**
 * Gestiona la persistencia y las consultas de Usuario mediante JDBC.
 */
public class UsuarioDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM Usuario";
    private static final String SQL_INSERT = "INSERT INTO Usuario (dni, nombre, email, contrasena_hash) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE_PERFIL = "UPDATE Usuario SET nombre = ?, email = ? WHERE dni = ?";
    private static final String SQL_DELETE = "DELETE FROM Usuario WHERE dni = ?";
    private ContrasenaHash PasswordUtil;

    /**
     * Consulta los usuarios registrados y sus datos de acceso; cierra la conexión al terminar.
     * @return registros encontrados; una lista vacía si no hay resultados
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public List<Usuario> getAll() throws SQLException {
        List<Usuario> resultado = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();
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

        return resultado;
    }

    /**
     * Registra un usuario y almacena un hash PBKDF2 de la contraseña, sin guardar el texto original.
     * @param u usuario nuevo con DNI, nombre, correo y contraseña en texto para calcular su hash
     * @return true si la operación se completa; false si no se realiza
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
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

    /**
     * Guarda el nombre y el correo del usuario identificado por su DNI; la validación corresponde al controlador.
     * @param usuario usuario cuyos datos se utilizan en la operación
     * @return true si la operación se completa; false si no se realiza
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public boolean actualizarPerfil(Usuario usuario) throws SQLException {

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_PERFIL)) {
                ps.setString(1, usuario.getNombre());
                ps.setString(2, usuario.getEmail());
                ps.setString(3, usuario.getDNI());

                if (ps.executeUpdate() == 0) {
                    return false;
                }
            }
        }
        return true;
    }
    /**
     * Elimina al usuario si las restricciones de la base de datos lo permiten; no elimina sus instancias.
     * @param usuario usuario cuyos datos se utilizan en la operación
     * @return true si la operación se completa; false si no se realiza
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public boolean eliminar(Usuario usuario) throws SQLException {

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
                ps.setString(1, usuario.getDNI());

                if (ps.executeUpdate() == 0) {
                    return false;
                }
            }
        }
        return true;
    }

}
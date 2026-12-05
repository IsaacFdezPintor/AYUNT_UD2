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

// Gestiona el acceso a los datos de los usuarios en la base de datos.
public class UsuarioDAO {

    // SELECT * pide todas las columnas de la tabla Usuario.
    private static final String SQL_GET_ALL = "SELECT * FROM Usuario";
    // Inserta unUsuario con el DNI, el nombre, el correo y el hash de la contraseña.
    private static final String SQL_INSERT = "INSERT INTO Usuario (dni, nombre, email, contrasena_hash) VALUES (?, ?, ?, ?)";
    // Cambia el nombre y el correo del usuario cuyo DNI coincide con el indicado en WHERE.
    private static final String SQL_UPDATE_PERFIL = "UPDATE Usuario SET nombre = ?, email = ? WHERE dni = ?";
    // Eliminar un usuario de la base de datos
    private static final String SQL_DELETE = "DELETE FROM Usuario WHERE dni = ?";
    private ContrasenaHash PasswordUtil;

    // Obtiene todos los usuarios guardados en la base de datos. Si todo va bien devuelve una lista de Usuarios si no una lista vacia
    public List<Usuario> getAll() throws SQLException {
        List<Usuario> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            // Devuelve una lista vacía si no se puede obtener la conexión.
            if (conn == null) {
                return resultado;
            }

            // Prepara el SELECT y lo ejecuta con executeQuery(), que devuelve las filas en un ResultSet.
            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
                 ResultSet rs = ps.executeQuery()) {

                // rs.next() avanza a la siguiente fila mientras queden resultados.
                // Lee las columnas de cada fila, crea un Usuario y lo añade a la lista.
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

    // Guarda un usuario nuevo en la base de datos. Devuelve tru si todo va bien o false si hay algun error
    public boolean save(Usuario u) throws SQLException {
        Connection conn = ConnectionBD.getConnection();

        // Devuelve false si no se puede obtener la conexión.
        if (conn == null) {
            return false;
        }

        // Prepara la inserción con los datos del usuario.
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, u.getDNI());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getEmail());
            // Calcula el hash de la contraseña antes de guardarla.
            ps.setString(4, PasswordUtil.hash(u.getPassword()));

            // Devuelve false si la inserción no añade ninguna fila.
            if ( ps.executeUpdate() == 0){
                return false;
            }
        }
        return true;
    }

    // Actualiza el nombre y el correo del usuario identificado por su DNI. Si falla devuelve false si no devuleve true
    public boolean actualizarPerfil(Usuario usuario) throws SQLException {

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            // Asigna el nombre, el correo y el DNI a los parámetros de la sentencia.
            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_PERFIL)) {
                ps.setString(1, usuario.getNombre());
                ps.setString(2, usuario.getEmail());
                ps.setString(3, usuario.getDNI());

                // Devuelve false si la sentencia no actualiza ninguna fila.
                if (ps.executeUpdate() == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    //Elimina un usuario
    public boolean eliminar(Usuario usuario) throws SQLException {

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            // Envia el dni del usuario que queremos eliminar
            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
                ps.setString(1, usuario.getDNI());

                // Devuelve false si la sentencia no actualiza ninguna fila.
                if (ps.executeUpdate() == 0) {
                    return false;
                }
            }
        }
        return true;
    }

}
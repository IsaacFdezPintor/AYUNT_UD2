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

// Gestiona la consulta y el registro de departamentos en la base de datos.
public class DepartamentoDAO {

    // Obtiene todas las columnas de la tabla Departamento.
    private static final String SQL_GET_ALL = "SELECT * FROM Departamento";

    // INSERT añade un departamento con su nombre y el hash de su contraseña.
    private static final String SQL_INSERT = "INSERT INTO Departamento (nombre,contrasena_hash) VALUES (?, ?)";

    private ContrasenaHash PasswordUtil;

    // Obtiene todos los departamentos guardados.
    public List<Departamento> getAll() throws SQLException {
        List<Departamento> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            // Devuelve una lista vacía si no se puede obtener la conexión.
            if (conn == null) {
                return resultado;
            }

            // Ejecuta el SELECT y recoge las filas en un ResultSet.
            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
                 ResultSet rs = ps.executeQuery()) {

                // Recorre las filas y crea un Departamento con el ID, el nombre y el hash de cada una.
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

   // Guarda un departamento nuevo en la base de datos.
   public boolean save (Departamento departamento) throws SQLException {
        Connection conn = ConnectionBD.getConnection();

        // Devuelve false si no se puede obtener la conexión.
        if (conn == null) {
            return false;
        }

        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, departamento.getNombre());
            // Calcula el hash de la contraseña y lo asigna al segundo parámetro.
            ps.setString(2, PasswordUtil.hash(departamento.getContrasena()));

            // Devuelve false si el INSERT no añade ninguna fila.
            if (ps.executeUpdate() == 0){
                return false;
            }
        }
        return true;
    }

    // TODO Actualizar Departamento

    // TODO Filtrar por Usuario

    // TODO Filtrar por Estado de la Instancia

    //TODO Filtrar por fecha

    //TODO Eliminar departamento

}
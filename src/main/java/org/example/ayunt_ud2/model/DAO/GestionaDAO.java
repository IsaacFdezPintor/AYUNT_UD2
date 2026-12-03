package org.example.ayunt_ud2.model.DAO;

import org.example.ayunt_ud2.model.connection.ConnectionBD;
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.model.entity.Instancia;
import org.example.ayunt_ud2.model.entity.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

// Guarda las asignaciones de instancias a departamentos en la tabla Gestiona.
public class GestionaDAO {

    // INSERT añade una fila por cada departamento asignado a la instancia.
    private static final String SQL_INSERT_ASIGNACION = "INSERT INTO Gestiona (id_departamento, numero_registro) VALUES (?, ?)";

    // Guarda las asignaciones.
    public boolean asignarDepartamentos(int numeroRegistro, List<Departamento> departamentos) throws SQLException {

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }
            // Ejecuta el SELECT y recoge las filas en un ResultSet.
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_ASIGNACION);) {
                ps.setInt(2, numeroRegistro);

                // Inserta una asignación por cada departamento seleccionado.
                for (Departamento departamento : departamentos) {
                    ps.setInt(1, departamento.getId());

                }
                if (ps.executeUpdate() == 0) {
                    return false;
                }
            }
        }
        return true;
    }
}

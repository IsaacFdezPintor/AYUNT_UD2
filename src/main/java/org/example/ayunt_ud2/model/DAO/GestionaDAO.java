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


    private static final String SQL_INSERT_ASIGNACION = "INSERT INTO Gestiona (id_departamento, numero_registro) VALUES (?, ?)";

    public boolean asignarDepartamentos(int numeroRegistro, List<Departamento> departamentos) throws SQLException {

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_ASIGNACION)) {
                for (Departamento departamento : departamentos) {
                    ps.setInt(1, departamento.getId());
                    ps.setInt(2, numeroRegistro);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            return true;
        }
    }
}
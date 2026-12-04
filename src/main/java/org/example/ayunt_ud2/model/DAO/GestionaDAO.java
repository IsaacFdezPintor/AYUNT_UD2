package org.example.ayunt_ud2.model.DAO;

import org.example.ayunt_ud2.model.connection.ConnectionBD;
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.model.entity.Instancia;
import org.example.ayunt_ud2.model.entity.Usuario;
import org.example.ayunt_ud2.model.entity.Gestiona;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

// Guarda las asignaciones de instancias a departamentos en la tabla Gestiona.
public class GestionaDAO {
    private static final String SQL_SELECT_POR_DEPARTAMENTO = "SELECT i.*, g.* "
                                                                + "FROM Gestiona g INNER JOIN Instancia i "
                                                                + "ON i.numero_registro = g.numero_registro "
                                                                + "WHERE g.id_departamento = ? "
                                                                + "ORDER BY i.fecha_presentacion DESC, i.numero_registro DESC";

    // Devuelve los datos de instancia , gestiona y departemento de una instanca especifica
    private static final String SQL_GET_POR_NUMERO_REGISTRO = "SELECT i.* g.* ,d.* " +
                                                                "FROM Gestiona AS g " +
                                                                "INNER JOIN Instancia AS i " +
                                                                "ON i.numero_registro = g.numero_registro " +
                                                                "INNER JOIN Departamento AS d " +
                                                                "ON d.id = g.id_departamento " +
                                                                "WHERE i.numero_registro = ?";

    // INSERT añade una fila por cada departamento asignado a la instancia.
    private static final String SQL_INSERT_ASIGNACION = "INSERT INTO Gestiona (id_departamento, numero_registro) VALUES (?, ?)";

    // CUENTA todos los departamentos que gestiona una Instancia
    private static final String SQL_CONTAR_DEPARTAMENTOS = "SELECT COUNT(*) AS total  FROM Gestiona WHERE numero_registro = ?";

    // Consulta las solicitudes y el estado que tienen en este departamento.
    public List<Gestiona> getPorDepartamento(Departamento departamento) throws SQLException {
        List<Gestiona> resultado = new ArrayList<>();
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                throw new SQLException("No se pudo conectar con la base de datos.");
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_SELECT_POR_DEPARTAMENTO)) {
                ps.setInt(1, departamento.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Usuario usuario = new Usuario(rs.getString("dni_usuario"), null, null, null);
                        Instancia instancia = new Instancia(rs.getInt("numero_registro"),
                                rs.getDate("fecha_presentacion").toLocalDate(),
                                rs.getString("asunto"), rs.getString("contenido"), usuario);
                        Gestiona gestion = new Gestiona(instancia, departamento,
                                rs.getString("estado"), rs.getString("observacion"));
                        java.sql.Date fecha = rs.getDate("fecha_aprobacion");
                        gestion.setFechaAprobacion(fecha == null ? null : fecha.toLocalDate());
                        resultado.add(gestion);
                    }
                }
            }
        }
        return resultado;
    }

    // Guarda las asignaciones.
    public boolean asignarDepartamentos(Instancia instancia, List<Departamento> departamentos) throws SQLException {
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }
            // Ejecuta el SELECT y recoge las filas en un ResultSet.
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_ASIGNACION);) {
                ps.setInt(2, instancia.getNumero_registro());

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

    // Saca toda la información de Instancia , Gestiona , Departamento
    public List<Gestiona> getPorNumeroRegistro(Instancia instancia) throws SQLException {

        List<Gestiona> resultado = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();

        if (conn == null) {
            return resultado;
        }

        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_POR_NUMERO_REGISTRO)) {

            ps.setInt(1, instancia.getNumero_registro());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario usuario = new Usuario(
                            rs.getString("dni_usuario"),
                            null,
                            null,
                            null
                    );

                    Instancia instanciaNuevo = new Instancia(
                            rs.getInt("numero_registro"),
                            rs.getDate("fecha_presentacion").toLocalDate(),
                            rs.getString("asunto"),
                            rs.getString("contenido"),
                            usuario
                    );

                    Departamento departamento = new Departamento(
                            rs.getInt("id_departamento"),
                            rs.getString("nombre_departamento"),
                            null
                    );

                    resultado.add(new Gestiona(instancia, departamento, rs.getString("estado"), rs.getString("observacion")));
                }
            }
        }

        return resultado;
    }

    //TODO Actualizar Estado de Instancia

}

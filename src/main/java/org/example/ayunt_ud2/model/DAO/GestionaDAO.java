package org.example.ayunt_ud2.model.DAO;

import org.example.ayunt_ud2.model.connection.ConnectionBD;
import org.example.ayunt_ud2.model.entity.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

// Guarda las asignaciones de instancias a departamentos en la tabla Gestiona.
public class GestionaDAO {
    private static final String SQL_SELECT_POR_DEPARTAMENTO = "SELECT i.*, g.* "
                                                                + "FROM Gestiona g INNER JOIN Instancia i "
                                                                + "ON i.numero_registro = g.numero_registro "
                                                                + "WHERE g.id_departamento = ? "
                                                                + "ORDER BY i.fecha_presentacion DESC, i.numero_registro DESC";

    private static final String SQL_GET_POR_NUMERO_REGISTRO = """
            SELECT g.id_departamento, d.nombre AS nombre_departamento, g.estado, g.observacion
            FROM Gestiona g
            INNER JOIN Departamento d ON d.id = g.id_departamento
            WHERE g.numero_registro = ?
            ORDER BY g.id_departamento
            """;

    // INSERT añade una fila por cada departamento asignado a la instancia.
    private static final String SQL_INSERT_ASIGNACION = "INSERT INTO Gestiona (id_departamento, numero_registro) VALUES (?, ?)";

    private static final String SQL_SELECT_POR_ESTADO = "SELECT i.*, g.* "
                                                                + "FROM Gestiona g INNER JOIN Instancia i "
                                                                + "ON i.numero_registro = g.numero_registro "
                                                                + "WHERE g.estado = ? "
                                                                + "ORDER BY i.fecha_presentacion DESC, i.numero_registro DESC";

    // Consulta las solicitudes y el estado que tienen en este departamento.
    public List<Gestiona> getPorDepartamento(Departamento departamento) throws SQLException {
        List<Gestiona> resultado = new ArrayList<>();
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_SELECT_POR_DEPARTAMENTO)) {
                ps.setInt(1, departamento.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Usuario usuario = new Usuario(
                                rs.getString("dni_usuario"),
                                null,
                                null,
                                null);

                        Instancia instancia = new Instancia(
                                rs.getInt("numero_registro"),
                                rs.getDate("fecha_presentacion").toLocalDate(),
                                rs.getString("asunto"),
                                rs.getString("contenido"), usuario);

                        Gestiona gestion = new Gestiona(instancia, departamento,
                                rs.getString("estado"),
                                rs.getString("observacion"));
                                rs.getDate("fecha_aprobacion");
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
        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_GET_POR_NUMERO_REGISTRO)) {
            ps.setInt(1, instancia.getNumero_registro());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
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

    //TODO INSTACIA DE USUARIO FILTRAR POR ESTADO
    public List<Gestiona> getPorEstado(Estado estado) throws SQLException {
        List<Gestiona> resultado = new ArrayList<>();
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_SELECT_POR_DEPARTAMENTO)) {
                ps.setString(1, estado.getName());
                try (ResultSet rs = ps.executeQuery()) {
                    Usuario usuario = new Usuario(
                            rs.getString("dni_usuario"),
                            null,
                            null,
                            null);

                    Instancia instancia = new Instancia(
                            rs.getInt("numero_registro"),
                            rs.getDate("fecha_presentacion").toLocalDate(),
                            rs.getString("asunto"),
                            rs.getString("contenido"), usuario);

                    Departamento departamento = new Departamento(
                            rs.getInt("id_departameto"),
                            null,
                            null
                    );

                    Gestiona gestion = new Gestiona(instancia, departamento,
                            rs.getString("estado"),
                            rs.getString("observacion"));
                            rs.getDate("fecha_aprobacion");

                    resultado.add(gestion);
                    }
                }
            }
        return resultado;
    }

}

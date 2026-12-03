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
        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, Date.valueOf(instancia.getF_Presentada()));
                ps.setString(2, instancia.getAsunto());
                ps.setString(3, instancia.getContenido());
                ps.setString(4, instancia.getUsuario().getDNI());

                if (ps.executeUpdate() != 1) {
                    return false;
                }

                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (!claves.next()) {
                        return false;
                    }
                    instancia.setNumero_registro(claves.getInt(1));
                }

                return true;
            }
        }
    }
    private static final String SQL_GET_POR_DNI_USUARIO =
            "SELECT numero_registro, fecha_presentacion, asunto, contenido, dni_usuario " +
                    "FROM Instancia " +
                    "WHERE dni_usuario = ? " +
                    "ORDER BY fecha_presentacion DESC";




    public List<Instancia> getPorDniUsuario(String dniUsuario)
            throws SQLException {

        List<Instancia> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_GET_POR_DNI_USUARIO)) {
                ps.setString(1, dniUsuario);

                try (ResultSet rs = ps.executeQuery()) {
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
        }

        return resultado;
    }

    private static final String SQL_GET_POR_DNI_Y_DEPARTAMENTO =
            "SELECT DISTINCT i.numero_registro, i.fecha_presentacion, " +
                    "i.asunto, i.contenido, i.dni_usuario " +
                    "FROM Instancia i " +
                    "INNER JOIN Gestiona g " +
                    "ON i.numero_registro = g.numero_registro " +
                    "WHERE i.dni_usuario = ? " +
                    "AND g.id_departamento = ? " +
                    "ORDER BY i.fecha_presentacion DESC";

    public List<Instancia> getPorDniUsuarioYDepartamento(
            String dniUsuario,
            int idDepartamento
    ) throws SQLException {

        List<Instancia> resultado = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection()) {
            if (conn == null) {
                return resultado;
            }

            try (PreparedStatement ps =
                         conn.prepareStatement(SQL_GET_POR_DNI_Y_DEPARTAMENTO)) {

                ps.setString(1, dniUsuario);
                ps.setInt(2, idDepartamento);

                try (ResultSet rs = ps.executeQuery()) {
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
        }

        return resultado;
    }
}
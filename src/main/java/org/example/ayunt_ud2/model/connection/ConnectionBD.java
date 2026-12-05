package org.example.ayunt_ud2.model.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Crea conexiones JDBC a partir de la configuración XML.
 */
public class ConnectionBD {

    private static final String FILE = "src/connection.xml";

    /**
     * Abre una conexión JDBC con la configuración del archivo connection.xml; el llamador debe cerrarla.
     * @return connection de la entidad o configuración
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    public static Connection getConnection() throws SQLException {
        ConnectionProperties properties =
                XMLManager.readXML(new ConnectionProperties(), FILE);

        return DriverManager.getConnection(
                properties.getURL(),
                properties.getUser(),
                properties.getPassword()
        );
    }
}
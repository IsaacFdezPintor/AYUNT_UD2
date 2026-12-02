package org.example.ayunt_ud2.model.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionBD {

    private static final String FILE = "src/connection.xml";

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
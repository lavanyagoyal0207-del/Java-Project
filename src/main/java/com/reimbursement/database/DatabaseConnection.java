package com.reimbursement.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static Properties loadProperties() throws SQLException {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class
                .getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new SQLException("db.properties was not found in resources.");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new SQLException("Unable to load database configuration.", e);
        }
        return properties;
    }

    public static Connection getConnection() throws SQLException {
        // Keep connection credentials in the external properties file, not in Java code.
        Properties properties = loadProperties();
        return DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.username"),
                properties.getProperty("db.password"));
    }
}

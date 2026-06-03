package com.pao.laboratory12.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private static DatabaseConnection instance;
    private final Connection connection;

    private DatabaseConnection() throws IOException, SQLException {
        Properties props = new Properties();
        try (InputStream classpathInput = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (classpathInput != null) {
                props.load(classpathInput);
            } else {
                Path path = Path.of("src/com/pao/laboratory12/resources/db.properties");
                try (InputStream fileInput = Files.newInputStream(path)) {
                    props.load(fileInput);
                }
            }
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user", "");
        String password = props.getProperty("db.password", "");
        connection = DriverManager.getConnection(url, user, password);

        try (var stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException ignored) {
        }
    }

    public static synchronized DatabaseConnection getInstance() throws IOException, SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() throws SQLException {
        if (!connection.isClosed()) {
            connection.close();
        }
    }
}

package com.pao.proiect.fooddelivery.util;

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
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                props.load(input);
            } else {
                Path path = Path.of("src/com/pao/proiect/fooddelivery/resources/db.properties");
                try (InputStream fileInput = Files.newInputStream(path)) {
                    props.load(fileInput);
                }
            }
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user", "");
        String password = props.getProperty("db.password", "");
        connection = DriverManager.getConnection(url, user, password);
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

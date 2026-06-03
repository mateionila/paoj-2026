package com.pao.laboratory12.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class SchemaInitializer {
    public static void init(Connection connection) throws IOException, SQLException {
        try (InputStream input = SchemaInitializer.class.getClassLoader().getResourceAsStream("schema-sqlite.sql")) {
            if (input == null) {
                throw new IOException("Nu gasesc schema-sqlite.sql in resources.");
            }
            String sql = new String(input.readAllBytes());
            for (String statement : sql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    try (Statement st = connection.createStatement()) {
                        st.execute(trimmed);
                    }
                }
            }
        }
    }
}

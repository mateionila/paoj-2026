package com.pao.proiect.fooddelivery.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class SchemaInitializer {
    private SchemaInitializer() {
    }

    public static void init(Connection connection) throws IOException, SQLException {
        String sql = citesteSchema();
        for (String statement : sql.split(";")) {
            String trimmed = statement.trim();
            if (!trimmed.isEmpty()) {
                try (Statement st = connection.createStatement()) {
                    st.execute(trimmed);
                }
            }
        }
    }

    private static String citesteSchema() throws IOException {
        try (InputStream input = SchemaInitializer.class.getClassLoader().getResourceAsStream("schema.sql")) {
            if (input != null) {
                return new String(input.readAllBytes());
            }
        }
        Path path = Path.of("src/com/pao/proiect/fooddelivery/resources/schema.sql");
        return Files.readString(path);
    }
}

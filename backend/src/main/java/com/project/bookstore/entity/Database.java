package com.project.bookstore.entity;

import java.sql.Statement;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private static final String DB_FILE = "bookstore.db";
    private static final String URL = "jdbc:sqlite:" + DB_FILE;

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
    public static void init() throws Exception {
        if (new File(DB_FILE).exists()) return; // already set up

        String sql;
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        try (Connection conn = getConnection();
            Statement stmt = conn.createStatement()) {
            for (String statement : sql.split(";")) {
                if (!statement.trim().isEmpty()) {
                    stmt.execute(statement);
                }
            }
        }
    }
}

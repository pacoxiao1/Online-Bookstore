package com.project.bookstore;

import java.sql.Statement;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Database {
    // Tests set bookstore.db to a temporary file. The app keeps the default.
    private static String dbFile() {
        String file = System.getProperty("bookstore.db", "bookstore.db");
        if (file == null || file.isBlank()) {
            return "bookstore.db";
        }
        return file;
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile());

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    // Creates the tables from create_schema.sql, then loads sample rows from initialize_data.sql 
    public static void init() throws Exception {
        if (new File(dbFile()).exists()) return; // already set up

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            runScript(conn, "/create_schema.sql");
            runScript(conn, "/initialize_data.sql");
            conn.commit();
        } catch (Exception e) {
            // remove half-built database, so init() doesn't skip on accident
            new File(dbFile()).delete();
            throw e;
        }
    }

    private static void runScript(Connection conn, String resource) throws Exception {
        String sql;
        try (InputStream in = Database.class.getResourceAsStream(resource)) {
            if (in == null) return;
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        try (Statement stmt = conn.createStatement()) {
            for (String statement : splitStatements(sql)) {
                stmt.execute(statement);
            }
        }
    }

    // Splits on semicolons that are outside single-quoted strings
    private static List<String> splitStatements(String sql) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (char c : sql.toCharArray()) {
            if (c == '\'') {
                inQuotes = !inQuotes;
            }
            if (c == ';' && !inQuotes) {
                addIfNotBlank(statements, current);
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        addIfNotBlank(statements, current);
        return statements;
    }

    private static void addIfNotBlank(List<String> statements, StringBuilder sb) {
        String s = sb.toString().trim();
        if (!s.isEmpty()) {
            statements.add(s);
        }
    }
}

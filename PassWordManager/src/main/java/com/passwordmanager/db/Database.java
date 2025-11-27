package com.passwordmanager.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String DB_URL = "jdbc:sqlite:passwords.db";

    // Get database connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // Initialize tables
    public static void initialize() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Table for storing master password
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS master_password (" +
                            "id INTEGER PRIMARY KEY, " +
                            "hash TEXT NOT NULL, " +
                            "salt TEXT NOT NULL)"
            );

            // Table for storing encrypted credentials
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS credentials (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "website TEXT NOT NULL, " +
                            "username TEXT NOT NULL, " +
                            "password TEXT NOT NULL)"
            );

            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize database.", e);
        }
    }
}

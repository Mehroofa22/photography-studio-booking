package com.photography.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection class to handle Oracle Database connections using JDBC.
 */
public class DBConnection {
    // Database credentials
    private static final String URL = "jdbc:oracle:thin:@localhost:1521/FREE";
    private static final String USERNAME = "c##alan24";
    private static final String PASSWORD = "alan";

    /**
     * Establishes a connection to the Oracle database.
     * @return Connection object if successful, null otherwise.
     */
    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Load Oracle JDBC driver
            Class.forName("oracle.jdbc.OracleDriver");
            // Establish connection
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("Database Connected Successfully!");
        } catch (ClassNotFoundException e) {
            System.err.println("Oracle JDBC Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Connection Failed! Check output console: " + e.getMessage());
        }
        return conn;
    }

    /**
     * Main method for testing the connection.
     */
    public static void main(String[] args) {
        Connection conn = getConnection();
        if (conn != null) {
            try {
                conn.close();
                System.out.println("Connection Closed.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

package com.pharmacy.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseUtil {
    private static final String URL = "jdbc:mysql://localhost:3306/pharmacy_dbf?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "Nediye@87";

    static {
        try {
            // Load the MySQL JDBC driver
            System.out.println("Loading MySQL JDBC driver...");
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL JDBC driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("Failed to load MySQL JDBC driver");
            e.printStackTrace();
            throw new ExceptionInInitializerError("Failed to load MySQL JDBC driver");
        }
    }

    public static Connection getConnection() throws SQLException {
        System.out.println("Attempting to connect to database...");
        System.out.println("URL: " + URL);
        System.out.println("User: " + USER);

        try {
            // Try with properties for better error reporting
            Properties props = new Properties();
            props.setProperty("user", USER);
            props.setProperty("password", PASSWORD);
            props.setProperty("useSSL", "false");
            props.setProperty("autoReconnect", "true");
            props.setProperty("serverTimezone", "UTC");

            Connection conn = DriverManager.getConnection(URL, props);

            if (conn != null) {
                System.out.println("Successfully connected to the database");
                System.out.println("Database: " + conn.getCatalog());
                System.out.println("Auto-commit: " + conn.getAutoCommit());
            } else {
                System.err.println("Failed to make connection to the database");
            }

            return conn;
        } catch (SQLException e) {
            System.err.println("SQL Exception while getting connection: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            throw e;
        }
    }

    public static void close(Connection conn, PreparedStatement stmt, ResultSet rs) {
        if (rs != null) {
            try {
                if (!rs.isClosed()) {
                    rs.close();
                    System.out.println("ResultSet closed successfully");
                }
            } catch (SQLException e) {
                System.err.println("Error closing ResultSet: " + e.getMessage());
                e.printStackTrace();
            }
        }

        if (stmt != null) {
            try {
                if (!stmt.isClosed()) {
                    stmt.close();
                    System.out.println("Statement closed successfully");
                }
            } catch (SQLException e) {
                System.err.println("Error closing Statement: " + e.getMessage());
                e.printStackTrace();
            }
        }

        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    System.out.println("Connection closed successfully");
                }
            } catch (SQLException e) {
                // Log the error
                e.printStackTrace();
            }
        }
    }

    public static void close(Connection conn, PreparedStatement stmt) {
        close(conn, stmt, null);
    }

    public static void close(Connection conn) {
        close(conn, null, null);
    }
}

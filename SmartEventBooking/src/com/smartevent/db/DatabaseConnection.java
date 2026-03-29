package com.smartevent.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton database connection manager.
 * Handles MySQL JDBC connections for the Smart Event Booking System.
 */
public class DatabaseConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/smart_event_booking";
    private static final String USER     = "root";       // Change to your MySQL username
    private static final String PASSWORD = "Raj@2505";   // Change to your MySQL password

    private static Connection connection = null;

    private DatabaseConnection() {}

    /**
     * Returns the singleton Connection, creating it if necessary.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Database connected successfully.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-j to classpath.", e);
            }
        }
        return connection;
    }

    /** Closes the connection if open. Call on application exit. */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}

package com.employee.db;

import java.sql.*;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Simple Connection Manager with a tiny connection pool.
 * For production use HikariCP or similar.
 */
public class ConnectionManager {
    private static final String URL = "jdbc:mysql://localhost:3306/employee_db";
    private static final String USER = "root";
    private static final String PASSWORD = "hari123"; // change to your root password

    private static final int POOL_SIZE = 5;
    private static final Deque<Connection> pool = new ArrayDeque<>();

    static {
        try {
            for (int i = 0; i < POOL_SIZE; i++) {
                Connection c = DriverManager.getConnection(URL, USER, PASSWORD);
                pool.add(c);
            }
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                synchronized (pool) {
                    while (!pool.isEmpty()) {
                        try { pool.remove().close(); } catch (Exception ignored) {}
                    }
                }
            }));
        } catch (SQLException e) {
            System.err.println("Failed to initialize connection pool: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        synchronized (pool) {
            if (!pool.isEmpty()) return pool.remove();
        }
        // fallback
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void releaseConnection(Connection c) {
        if (c == null) return;
        try {
            if (c.isClosed()) return;
            synchronized (pool) {
                if (pool.size() < POOL_SIZE) pool.add(c);
                else c.close(); // pool full
            }
        } catch (SQLException e) {
            try { c.close(); } catch (Exception ignored) {}
        }
    }
}

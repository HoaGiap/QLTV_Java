package com.qltv.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/qltv_01?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&user=root&password=";

    
    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException e) {
            System.err.println("Connection Failed: " + e.getMessage());
            throw e;
        }
    }
}

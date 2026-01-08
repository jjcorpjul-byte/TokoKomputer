package com.ecommerce.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/tubes_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&autoReconnect=true&failOverReadOnly=false";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    public static Connection getConnection() throws SQLException {
        Connection conn = null;
        try {
            Class.forName(DRIVER);
            System.out.println("[OK] Driver MySQL loaded successfully");
            
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[OK] Database connection established: " + URL);
            return conn;
            
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] Driver Error: " + e.getMessage());
            e.printStackTrace();
            throw new SQLException("Driver tidak ditemukan: " + e.getMessage(), e);
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Database Connection Error: " + e.getMessage());
            System.err.println("URL: " + URL);
            System.err.println("USER: " + USER);
            e.printStackTrace();
            throw new SQLException("Gagal koneksi ke database. Pastikan MySQL running dan database 'tubes_db' sudah dibuat. Error: " + e.getMessage(), e);
        }
    }
}

package com.tracker;
import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectionProvider {
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Change "your_password" to match your local MySQL Server password
            return DriverManager.getConnection("jdbc:mysql://localhost:3306/placement_db", "root", "your_password");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

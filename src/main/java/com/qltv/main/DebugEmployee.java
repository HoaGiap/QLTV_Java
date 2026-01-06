package com.qltv.main;

import com.qltv.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DebugEmployee {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT NHANVIENID, HOTEN FROM NHANVIEN")) {
            
            System.out.println("--- LIST OF EMPLOYEES ---");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("NHANVIENID") + " - Name: " + rs.getString("HOTEN"));
            }
            System.out.println("-------------------------");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

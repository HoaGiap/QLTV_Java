package com.qltv.main;

import com.qltv.util.DatabaseConnection;
import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("Dang kiem tra ket noi den SQL Server...");
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                System.out.println("------------------------------------------------");
                System.out.println("KET NOI THANH CONG! (Connection Successful)");
                System.out.println("Connected to: " + conn.getMetaData().getURL());
                System.out.println("------------------------------------------------");
            }
        } catch (Exception e) {
            System.err.println("------------------------------------------------");
            System.err.println("KET NOI THAT BAI! (Connection Failed)");
            System.err.println("Loi: " + e.getMessage());
            System.err.println("------------------------------------------------");
            System.err.println("Goi y khac phuc:");
            System.err.println("1. Kiem tra SQL Server Configuration Manager > TCP/IP da Enable chua?");
            System.err.println("2. Kiem tra ten server (LAPTOP-6L565TSS\\SQLEXPRESS) co dung khong?");
            System.err.println("3. Kiem tra DatabaseQLTV_01 co ton tai khong?");
        }
    }
}

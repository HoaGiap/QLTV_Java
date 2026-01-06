package com.qltv.dao;

import com.qltv.model.Employee;
import com.qltv.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    public List<Employee> getAllEmployees() {
        return searchEmployees("");
    }

    public List<Employee> searchEmployees(String keyword) {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM NHANVIEN WHERE HOTEN LIKE ? OR DIACHI LIKE ? OR SODIENTHOAI LIKE ? OR EMAIL LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String pattern = "%" + keyword + "%";
            pstmt.setNString(1, pattern);
            pstmt.setNString(2, pattern);
            pstmt.setNString(3, pattern);
            pstmt.setNString(4, pattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Employee e = new Employee();
                    e.setNhanVienId(rs.getInt("NHANVIENID"));
                    e.setHoTen(rs.getString("HOTEN"));
                    e.setVaiTro(rs.getString("VAITRO"));
                    e.setSoDienThoai(rs.getString("SODIENTHOAI"));
                    e.setEmail(rs.getString("EMAIL"));
                    e.setDiaChi(rs.getString("DIACHI"));
                    e.setTaiKhoan(rs.getString("TAIKHOAN"));
                    e.setMatKhau(rs.getString("MATKHAU"));
                    list.add(e);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public boolean addEmployee(Employee e) {
        String sql = "INSERT INTO NHANVIEN (HOTEN, VAITRO, SODIENTHOAI, EMAIL, DIACHI, TAIKHOAN, MATKHAU) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, e.getHoTen());
            pstmt.setString(2, e.getVaiTro());
            pstmt.setString(3, e.getSoDienThoai());
            pstmt.setString(4, e.getEmail());
            pstmt.setString(5, e.getDiaChi());
            pstmt.setString(6, e.getTaiKhoan());
            pstmt.setString(7, e.getMatKhau());
            return pstmt.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public boolean updateEmployee(Employee e) {
        String sql = "UPDATE NHANVIEN SET HOTEN=?, VAITRO=?, SODIENTHOAI=?, EMAIL=?, DIACHI=?, TAIKHOAN=?, MATKHAU=? WHERE NHANVIENID=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, e.getHoTen());
            pstmt.setString(2, e.getVaiTro());
            pstmt.setString(3, e.getSoDienThoai());
            pstmt.setString(4, e.getEmail());
            pstmt.setString(5, e.getDiaChi());
            pstmt.setString(6, e.getTaiKhoan());
            pstmt.setString(7, e.getMatKhau());
            pstmt.setInt(8, e.getNhanVienId());
            return pstmt.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public boolean deleteEmployee(int id) {
        String sql = "DELETE FROM NHANVIEN WHERE NHANVIENID=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
}

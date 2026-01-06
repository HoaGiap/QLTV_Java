package com.qltv.dao;

import com.qltv.model.Reader;
import com.qltv.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReaderDAO {

    public List<Reader> getAllReaders() {
        List<Reader> list = new ArrayList<>();
        String sql = "SELECT DOCGIAID, HOTEN, DIACHI, SODIENTHOAI, EMAIL, NGAYDANGKY FROM DOCGIA";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
             
            while (rs.next()) {
                Reader r = new Reader();
                r.setDocGiaId(rs.getInt("DOCGIAID"));
                r.setHoTen(rs.getString("HOTEN"));
                r.setDiaChi(rs.getString("DIACHI"));
                r.setSoDienThoai(rs.getString("SODIENTHOAI"));
                r.setEmail(rs.getString("EMAIL"));
                r.setNgayDangKy(rs.getDate("NGAYDANGKY"));
                list.add(r);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Reader> searchReaders(String keyword) {
        List<Reader> list = new ArrayList<>();
        String sql = "SELECT DOCGIAID, HOTEN, DIACHI, SODIENTHOAI, EMAIL, NGAYDANGKY FROM DOCGIA " +
                     "WHERE HOTEN LIKE ? OR DIACHI LIKE ? OR SODIENTHOAI LIKE ? OR EMAIL LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Reader r = new Reader();
                    r.setDocGiaId(rs.getInt("DOCGIAID"));
                    r.setHoTen(rs.getString("HOTEN"));
                    r.setDiaChi(rs.getString("DIACHI"));
                    r.setSoDienThoai(rs.getString("SODIENTHOAI"));
                    r.setEmail(rs.getString("EMAIL"));
                    r.setNgayDangKy(rs.getDate("NGAYDANGKY"));
                    list.add(r);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addReader(Reader reader) {
        String sql = "INSERT INTO DOCGIA (HOTEN, DIACHI, SODIENTHOAI, EMAIL, NGAYDANGKY) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, reader.getHoTen());
            pstmt.setString(2, reader.getDiaChi());
            pstmt.setString(3, reader.getSoDienThoai());
            pstmt.setString(4, reader.getEmail());
            pstmt.setDate(5, reader.getNgayDangKy());
            
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateReader(Reader reader) {
        String sql = "UPDATE DOCGIA SET HOTEN = ?, DIACHI = ?, SODIENTHOAI = ?, EMAIL = ?, NGAYDANGKY = ? WHERE DOCGIAID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, reader.getHoTen());
            pstmt.setString(2, reader.getDiaChi());
            pstmt.setString(3, reader.getSoDienThoai());
            pstmt.setString(4, reader.getEmail());
            pstmt.setDate(5, reader.getNgayDangKy());
            pstmt.setInt(6, reader.getDocGiaId());
            
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteReader(int docGiaId) {
        String sql = "DELETE FROM DOCGIA WHERE DOCGIAID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, docGiaId);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}

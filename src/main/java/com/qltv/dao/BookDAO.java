package com.qltv.dao;

import com.qltv.model.Book;
import com.qltv.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        // SQL query matches the logic in C# LoadData()
        String sql = "SELECT S.SACHID, S.TENSACH, TG.TENTACGIA, NXB.TENNHAXUATBAN, TL.TENTHELOAI, S.ISBN, S.NAMXUATBAN, S.SOLUONG " +
                     "FROM SACH S " +
                     "JOIN TACGIA TG ON S.TACGIAID = TG.TACGIAID " +
                     "JOIN NHAXUATBAN NXB ON S.NHAXUATBANID = NXB.NHAXUATBANID " +
                     "JOIN THELOAI TL ON S.THELOAIID = TL.THELOAIID";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
             
            while (rs.next()) {
                Book b = new Book();
                b.setSachId(rs.getInt("SACHID"));
                b.setTenSach(rs.getString("TENSACH"));
                b.setTenTacGia(rs.getString("TENTACGIA"));
                b.setTenNhaXuatBan(rs.getString("TENNHAXUATBAN"));
                b.setTenTheLoai(rs.getString("TENTHELOAI"));
                b.setIsbn(rs.getString("ISBN"));
                b.setNamXuatBan(rs.getInt("NAMXUATBAN"));
                b.setSoLuong(rs.getInt("SOLUONG"));
                list.add(b);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Book> searchBooks(String keyword) {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT S.SACHID, S.TENSACH, TG.TENTACGIA, NXB.TENNHAXUATBAN, TL.TENTHELOAI, S.ISBN, S.NAMXUATBAN, S.SOLUONG " +
                     "FROM SACH S " +
                     "INNER JOIN TACGIA TG ON S.TACGIAID = TG.TACGIAID " +
                     "INNER JOIN NHAXUATBAN NXB ON S.NHAXUATBANID = NXB.NHAXUATBANID " +
                     "INNER JOIN THELOAI TL ON S.THELOAIID = TL.THELOAIID " +
                     "WHERE S.TENSACH LIKE ? OR TG.TENTACGIA LIKE ? OR NXB.TENNHAXUATBAN LIKE ? OR TL.TENTHELOAI LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            pstmt.setNString(1, searchPattern);
            pstmt.setNString(2, searchPattern);
            pstmt.setNString(3, searchPattern);
            pstmt.setNString(4, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Book b = new Book();
                    b.setSachId(rs.getInt("SACHID"));
                    b.setTenSach(rs.getString("TENSACH"));
                    b.setTenTacGia(rs.getString("TENTACGIA"));
                    b.setTenNhaXuatBan(rs.getString("TENNHAXUATBAN"));
                    b.setTenTheLoai(rs.getString("TENTHELOAI"));
                    b.setIsbn(rs.getString("ISBN"));
                    b.setNamXuatBan(rs.getInt("NAMXUATBAN"));
                    b.setSoLuong(rs.getInt("SOLUONG"));
                    list.add(b);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<String> getAllCategories() {
        return getNamesFromTable("THELOAI", "TENTHELOAI");
    }

    public List<String> getAllPublishers() {
        return getNamesFromTable("NHAXUATBAN", "TENNHAXUATBAN");
    }

    private List<String> getNamesFromTable(String table, String column) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT " + column + " FROM " + table;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(column));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Helper methods for handling related entities inside transaction
    private int getOrInsert(Connection conn, String checkSql, String insertSql, String name) throws SQLException {
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, name);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        // Use Statement.RETURN_GENERATED_KEYS to get the new ID
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            insertStmt.setString(1, name);
            insertStmt.executeUpdate();
            try (ResultSet rs = insertStmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to get ID for: " + name);
    }

    public boolean addBook(Book book) {
        String sqlInsert = "INSERT INTO SACH (TENSACH, TACGIAID, NHAXUATBANID, THELOAIID, ISBN, NAMXUATBAN, SOLUONG) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // Resolve IDs for Author, Publisher, Category
            int authorId = getOrInsert(conn, 
                "SELECT TACGIAID FROM TACGIA WHERE TENTACGIA = ?", 
                "INSERT INTO TACGIA (TENTACGIA) VALUES (?)", 
                book.getTenTacGia());

            int pubId = getOrInsert(conn, 
                "SELECT NHAXUATBANID FROM NHAXUATBAN WHERE TENNHAXUATBAN = ?", 
                "INSERT INTO NHAXUATBAN (TENNHAXUATBAN) VALUES (?)", 
                book.getTenNhaXuatBan());

            int catId = getOrInsert(conn, 
                "SELECT THELOAIID FROM THELOAI WHERE TENTHELOAI = ?", 
                "INSERT INTO THELOAI (TENTHELOAI) VALUES (?)", 
                book.getTenTheLoai());

            try (PreparedStatement insertStmt = conn.prepareStatement(sqlInsert)) {
                insertStmt.setString(1, book.getTenSach());
                insertStmt.setInt(2, authorId);
                insertStmt.setInt(3, pubId);
                insertStmt.setInt(4, catId);
                insertStmt.setString(5, book.getIsbn());
                insertStmt.setInt(6, book.getNamXuatBan());
                insertStmt.setInt(7, book.getSoLuong());
                
                int affectedRows = insertStmt.executeUpdate();
                if (affectedRows > 0) {
                    conn.commit();
                    return true;
                }
            }
            conn.rollback();
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
        return false;
    }

    public boolean updateBook(Book book) {
        String sqlUpdate = "UPDATE SACH SET TENSACH = ?, TACGIAID = ?, NHAXUATBANID = ?, THELOAIID = ?, ISBN = ?, NAMXUATBAN = ?, SOLUONG = ? WHERE SACHID = ?";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int authorId = getOrInsert(conn, 
                "SELECT TACGIAID FROM TACGIA WHERE TENTACGIA = ?", 
                "INSERT INTO TACGIA (TENTACGIA) VALUES (?)", 
                book.getTenTacGia());

            int pubId = getOrInsert(conn, 
                "SELECT NHAXUATBANID FROM NHAXUATBAN WHERE TENNHAXUATBAN = ?", 
                "INSERT INTO NHAXUATBAN (TENNHAXUATBAN) VALUES (?)", 
                book.getTenNhaXuatBan());

            int catId = getOrInsert(conn, 
                "SELECT THELOAIID FROM THELOAI WHERE TENTHELOAI = ?", 
                "INSERT INTO THELOAI (TENTHELOAI) VALUES (?)", 
                book.getTenTheLoai());

            try (PreparedStatement updateStmt = conn.prepareStatement(sqlUpdate)) {
                updateStmt.setString(1, book.getTenSach());
                updateStmt.setInt(2, authorId);
                updateStmt.setInt(3, pubId);
                updateStmt.setInt(4, catId);
                updateStmt.setString(5, book.getIsbn());
                updateStmt.setInt(6, book.getNamXuatBan());
                updateStmt.setInt(7, book.getSoLuong());
                updateStmt.setInt(8, book.getSachId());
                
                int affectedRows = updateStmt.executeUpdate();
                if (affectedRows > 0) {
                    conn.commit();
                    return true;
                }
            }
            conn.rollback();
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
        return false;
    }

    public boolean deleteBook(int sachId) {
        String sql = "DELETE FROM SACH WHERE SACHID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setInt(1, sachId);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}

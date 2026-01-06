package com.qltv.dao;

import com.qltv.model.Book;
import com.qltv.model.Loan;
import com.qltv.model.LoanDetail;
import com.qltv.util.DatabaseConnection;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {

    public List<Loan> getAllLoans() {
        List<Loan> list = new ArrayList<>();
        String sql = "SELECT pm.PHIEUMUONID, pm.DOCGIAID, pm.NHANVIENID, pm.NGAYMUON, pm.NGAYHENTRA, " +
                     "dg.HOTEN as TenDocGia, nv.HOTEN as TenNhanVien " +
                     "FROM PHIEUMUON pm " +
                     "JOIN DOCGIA dg ON pm.DOCGIAID = dg.DOCGIAID " +
                     "JOIN NHANVIEN nv ON pm.NHANVIENID = nv.NHANVIENID";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Loan l = new Loan();
                l.setPhieuMuonId(rs.getInt("PHIEUMUONID"));
                l.setDocGiaId(rs.getInt("DOCGIAID"));
                l.setNhanVienId(rs.getInt("NHANVIENID"));
                l.setTenDocGia(rs.getString("TenDocGia"));
                l.setTenNhanVien(rs.getString("TenNhanVien"));
                l.setNgayMuon(rs.getDate("NGAYMUON"));
                l.setNgayHenTra(rs.getDate("NGAYHENTRA"));
                list.add(l);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public int createLoan(Loan loan) {
        String sql = "INSERT INTO PHIEUMUON (DOCGIAID, NHANVIENID, NGAYMUON, NGAYHENTRA) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, loan.getDocGiaId());
            pstmt.setInt(2, loan.getNhanVienId());
            pstmt.setDate(3, loan.getNgayMuon());
            pstmt.setDate(4, loan.getNgayHenTra());
            
            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public List<LoanDetail> getLoanDetails(int loanId) {
        List<LoanDetail> list = new ArrayList<>();
        String sql = "SELECT ct.CT_PHIEUMUONID, ct.SACHID, s.TENSACH, pt.NGAYTRA, pt.TRANGTHAI, pt.PHAT " +
                     "FROM CT_PHIEUMUON ct " +
                     "JOIN SACH s ON ct.SACHID = s.SACHID " +
                     "LEFT JOIN PHIEUTRA pt ON ct.CT_PHIEUMUONID = pt.CT_PHIEUMUONID " +
                     "WHERE ct.PHIEUMUONID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, loanId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    LoanDetail ld = new LoanDetail();
                    ld.setCtPhieuMuonId(rs.getInt("CT_PHIEUMUONID"));
                    ld.setPhieuMuonId(loanId);
                    ld.setSachId(rs.getInt("SACHID"));
                    ld.setTenSach(rs.getString("TENSACH"));
                    ld.setNgayTra(rs.getDate("NGAYTRA"));
                    
                    String trangThai = rs.getString("TRANGTHAI");
                    ld.setTinhTrang(trangThai != null ? trangThai : "Đang mượn");
                    
                    ld.setTienPhat(rs.getBigDecimal("PHAT"));
                    list.add(ld);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Logic: Thêm sách vào phiếu mượn -> Trừ số lượng sách
    public String addBookToLoan(int loanId, int bookId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Check stock
            String checkStock = "SELECT SOLUONG FROM SACH WHERE SACHID = ?";
            try (PreparedStatement pst = conn.prepareStatement(checkStock)) {
                pst.setInt(1, bookId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    int stock = rs.getInt("SOLUONG");
                    if (stock <= 0) return "Sách đã hết!";
                } else {
                    return "Sách không tồn tại!";
                }
            }

            // 2. Insert CT_PHIEUMUON
            String insert = "INSERT INTO CT_PHIEUMUON (PHIEUMUONID, SACHID) VALUES (?, ?)";
            try (PreparedStatement pst = conn.prepareStatement(insert)) {
                pst.setInt(1, loanId);
                pst.setInt(2, bookId);
                pst.executeUpdate();
            }

            // 3. Decrease Stock
            String update = "UPDATE SACH SET SOLUONG = SOLUONG - 1 WHERE SACHID = ?";
            try (PreparedStatement pst = conn.prepareStatement(update)) {
                pst.setInt(1, bookId);
                pst.executeUpdate();
            }

            conn.commit();
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return "Lỗi: " + e.getMessage();
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }

    // Logic: Trả sách -> Tạo phiếu trả -> Tính tiền phạt -> Cộng lại số lượng sách
    public String returnBook(int ctPhieuMuonId, int bookId, Date ngayTra, Date ngayHenTra) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Calculate fine
            long diff = ngayTra.getTime() - ngayHenTra.getTime();
            long daysLate = diff / (1000 * 60 * 60 * 24);
            BigDecimal fine = BigDecimal.ZERO;
            String status = "Đã trả";
            
            if (daysLate > 0) {
                status = "Quá hạn";
                fine = BigDecimal.valueOf(daysLate * 1000); // 1000 VND per day
            }

            // 1. Insert PHIEUTRA
            String insert = "INSERT INTO PHIEUTRA (CT_PHIEUMUONID, NGAYTRA, TRANGTHAI, PHAT) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pst = conn.prepareStatement(insert)) {
                pst.setInt(1, ctPhieuMuonId);
                pst.setDate(2, ngayTra);
                pst.setString(3, status);
                pst.setBigDecimal(4, fine);
                pst.executeUpdate();
            }

            // 2. Increase Stock
            String update = "UPDATE SACH SET SOLUONG = SOLUONG + 1 WHERE SACHID = ?";
            try (PreparedStatement pst = conn.prepareStatement(update)) {
                pst.setInt(1, bookId);
                pst.executeUpdate();
            }

            conn.commit();
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return "Lỗi: " + e.getMessage();
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }
}

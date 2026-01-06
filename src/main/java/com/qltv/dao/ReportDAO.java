package com.qltv.dao;

import com.qltv.model.ReportData;
import com.qltv.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public List<ReportData> getBorrowedBooks(Integer day, Integer month, Integer year, Integer readerId) {
        String sql = "SELECT PM.PHIEUMUONID, DG.HOTEN AS DOCGIA, S.TENSACH, PM.NGAYMUON, PM.NGAYHENTRA " +
                     "FROM PHIEUMUON PM " +
                     "JOIN DOCGIA DG ON PM.DOCGIAID = DG.DOCGIAID " +
                     "JOIN CT_PHIEUMUON CT ON PM.PHIEUMUONID = CT.PHIEUMUONID " +
                     "JOIN SACH S ON CT.SACHID = S.SACHID " +
                     "WHERE NOT EXISTS (SELECT 1 FROM PHIEUTRA PT WHERE PT.CT_PHIEUMUONID = CT.CT_PHIEUMUONID)";
        
        sql += buildDateAndReaderConditions(day, month, year, readerId, "PM.NGAYMUON");
        
        return executeQuery(sql, "Borrowed");
    }

    public List<ReportData> getOverdueBooks(Integer day, Integer month, Integer year, Integer readerId) {
        String sql = "SELECT PM.PHIEUMUONID, DG.HOTEN AS DOCGIA, S.TENSACH, PM.NGAYMUON, PM.NGAYHENTRA " +
                     "FROM PHIEUMUON PM " +
                     "JOIN DOCGIA DG ON PM.DOCGIAID = DG.DOCGIAID " +
                     "JOIN CT_PHIEUMUON CT ON PM.PHIEUMUONID = CT.PHIEUMUONID " +
                     "JOIN SACH S ON CT.SACHID = S.SACHID " +
                     "WHERE PM.NGAYHENTRA < GETDATE() AND NOT EXISTS (SELECT 1 FROM PHIEUTRA PT WHERE PT.CT_PHIEUMUONID = CT.CT_PHIEUMUONID)";
        
        sql += buildDateAndReaderConditions(day, month, year, readerId, "PM.NGAYHENTRA");

        return executeQuery(sql, "Overdue");
    }

    public List<ReportData> getReturnedBooks(Integer day, Integer month, Integer year, Integer readerId) {
        String sql = "SELECT PT.PHIEUTRAID, S.TENSACH, DG.HOTEN AS DOCGIA, PT.NGAYTRA, PT.TRANGTHAI, PT.PHAT " +
                     "FROM PHIEUTRA PT " +
                     "JOIN CT_PHIEUMUON CT ON PT.CT_PHIEUMUONID = CT.CT_PHIEUMUONID " +
                     "JOIN PHIEUMUON PM ON CT.PHIEUMUONID = PM.PHIEUMUONID " +
                     "JOIN SACH S ON CT.SACHID = S.SACHID " +
                     "JOIN DOCGIA DG ON PM.DOCGIAID = DG.DOCGIAID " +
                     "WHERE PT.TRANGTHAI = N'Đã trả' OR PT.TRANGTHAI = N'Quá hạn'";
        
        sql += buildDateAndReaderConditions(day, month, year, readerId, "PT.NGAYTRA");

        return executeQuery(sql, "Returned");
    }

    public List<ReportData> getLoanHistory(Integer day, Integer month, Integer year, Integer readerId) {
        String sql = "SELECT PM.PHIEUMUONID, DG.HOTEN AS DOCGIA, S.TENSACH, " +
                     "PM.NGAYMUON, PM.NGAYHENTRA, PT.NGAYTRA, PT.TRANGTHAI " +
                     "FROM PHIEUMUON PM " +
                     "JOIN DOCGIA DG ON PM.DOCGIAID = DG.DOCGIAID " +
                     "JOIN CT_PHIEUMUON CT ON PM.PHIEUMUONID = CT.PHIEUMUONID " +
                     "JOIN SACH S ON CT.SACHID = S.SACHID " +
                     "LEFT JOIN PHIEUTRA PT ON CT.CT_PHIEUMUONID = PT.CT_PHIEUMUONID " +
                     "WHERE 1=1";
        
        sql += buildDateAndReaderConditions(day, month, year, readerId, "PM.NGAYMUON");

        return executeQuery(sql, "History");
    }

    private String buildDateAndReaderConditions(Integer day, Integer month, Integer year, Integer readerId, String dateCol) {
        StringBuilder sb = new StringBuilder();
        if (readerId != null) {
            sb.append(" AND PM.DOCGIAID = ").append(readerId); // Note: For real app, use Parameters to prevent SQL Injection
        }
        if (day != null) {
             sb.append(" AND DAY(").append(dateCol).append(") = ").append(day);
             if (month != null) sb.append(" AND MONTH(").append(dateCol).append(") = ").append(month);
             if (year != null) sb.append(" AND YEAR(").append(dateCol).append(") = ").append(year);
        } else if (month != null) {
             sb.append(" AND MONTH(").append(dateCol).append(") = ").append(month);
             if (year != null) sb.append(" AND YEAR(").append(dateCol).append(") = ").append(year);
        } else if (year != null) {
             sb.append(" AND YEAR(").append(dateCol).append(") = ").append(year);
        }
        return sb.toString();
    }

    private List<ReportData> executeQuery(String sql, String type) {
        List<ReportData> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                ReportData r = new ReportData();
                r.setTenDocGia(rs.getString("DOCGIA"));
                r.setTenSach(rs.getString("TENSACH"));
                
                if (type.equals("Borrowed") || type.equals("Overdue") || type.equals("History")) {
                    r.setPhieuMuonId(rs.getInt("PHIEUMUONID"));
                    r.setNgayMuon(rs.getDate("NGAYMUON"));
                    r.setNgayHenTra(rs.getDate("NGAYHENTRA"));
                }
                
                if (type.equals("Returned")) {
                    r.setPhieuTraId(rs.getInt("PHIEUTRAID"));
                    r.setNgayTra(rs.getDate("NGAYTRA"));
                    r.setTrangThai(rs.getString("TRANGTHAI"));
                    r.setTienPhat(rs.getBigDecimal("PHAT"));
                }
                
                if (type.equals("History")) {
                    r.setNgayTra(rs.getDate("NGAYTRA"));
                     r.setTrangThai(rs.getString("TRANGTHAI"));
                }
                list.add(r);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}

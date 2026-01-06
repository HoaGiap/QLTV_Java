package com.qltv.model;

import java.sql.Date;
import java.math.BigDecimal;

public class ReportData {
    private int phieuMuonId;
    private int phieuTraId;
    private String tenDocGia;
    private String tenSach;
    private Date ngayMuon;
    private Date ngayHenTra;
    private Date ngayTra;
    private String trangThai;
    private BigDecimal tienPhat;

    public ReportData() {}

    public int getPhieuMuonId() { return phieuMuonId; }
    public void setPhieuMuonId(int phieuMuonId) { this.phieuMuonId = phieuMuonId; }

    public int getPhieuTraId() { return phieuTraId; }
    public void setPhieuTraId(int phieuTraId) { this.phieuTraId = phieuTraId; }

    public String getTenDocGia() { return tenDocGia; }
    public void setTenDocGia(String tenDocGia) { this.tenDocGia = tenDocGia; }

    public String getTenSach() { return tenSach; }
    public void setTenSach(String tenSach) { this.tenSach = tenSach; }

    public Date getNgayMuon() { return ngayMuon; }
    public void setNgayMuon(Date ngayMuon) { this.ngayMuon = ngayMuon; }

    public Date getNgayHenTra() { return ngayHenTra; }
    public void setNgayHenTra(Date ngayHenTra) { this.ngayHenTra = ngayHenTra; }

    public Date getNgayTra() { return ngayTra; }
    public void setNgayTra(Date ngayTra) { this.ngayTra = ngayTra; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public BigDecimal getTienPhat() { return tienPhat; }
    public void setTienPhat(BigDecimal tienPhat) { this.tienPhat = tienPhat; }
}

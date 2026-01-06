package com.qltv.model;

import java.sql.Date;

public class Loan {
    private int phieuMuonId;
    private int docGiaId;
    private int nhanVienId;
    private String tenDocGia;
    private String tenNhanVien;
    private Date ngayMuon;
    private Date ngayHenTra;

    public Loan() {}

    public int getPhieuMuonId() { return phieuMuonId; }
    public void setPhieuMuonId(int phieuMuonId) { this.phieuMuonId = phieuMuonId; }

    public int getDocGiaId() { return docGiaId; }
    public void setDocGiaId(int docGiaId) { this.docGiaId = docGiaId; }

    public int getNhanVienId() { return nhanVienId; }
    public void setNhanVienId(int nhanVienId) { this.nhanVienId = nhanVienId; }

    public String getTenDocGia() { return tenDocGia; }
    public void setTenDocGia(String tenDocGia) { this.tenDocGia = tenDocGia; }

    public String getTenNhanVien() { return tenNhanVien; }
    public void setTenNhanVien(String tenNhanVien) { this.tenNhanVien = tenNhanVien; }

    public Date getNgayMuon() { return ngayMuon; }
    public void setNgayMuon(Date ngayMuon) { this.ngayMuon = ngayMuon; }

    public Date getNgayHenTra() { return ngayHenTra; }
    public void setNgayHenTra(Date ngayHenTra) { this.ngayHenTra = ngayHenTra; }
}

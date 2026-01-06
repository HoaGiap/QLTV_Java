package com.qltv.model;

import java.sql.Date;
import java.math.BigDecimal;

public class LoanDetail {
    private int ctPhieuMuonId;
    private int phieuMuonId;
    private int sachId;
    private String tenSach;
    private Date ngayTra;
    private String tinhTrang; // "Đã trả", "Chưa trả"
    private BigDecimal tienPhat;

    public LoanDetail() {}

    public int getCtPhieuMuonId() { return ctPhieuMuonId; }
    public void setCtPhieuMuonId(int ctPhieuMuonId) { this.ctPhieuMuonId = ctPhieuMuonId; }

    public int getPhieuMuonId() { return phieuMuonId; }
    public void setPhieuMuonId(int phieuMuonId) { this.phieuMuonId = phieuMuonId; }

    public int getSachId() { return sachId; }
    public void setSachId(int sachId) { this.sachId = sachId; }

    public String getTenSach() { return tenSach; }
    public void setTenSach(String tenSach) { this.tenSach = tenSach; }

    public Date getNgayTra() { return ngayTra; }
    public void setNgayTra(Date ngayTra) { this.ngayTra = ngayTra; }

    public String getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(String tinhTrang) { this.tinhTrang = tinhTrang; }

    public BigDecimal getTienPhat() { return tienPhat; }
    public void setTienPhat(BigDecimal tienPhat) { this.tienPhat = tienPhat; }
}

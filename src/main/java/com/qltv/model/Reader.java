package com.qltv.model;

import java.sql.Date;

public class Reader {
    private int docGiaId;
    private String hoTen;
    private String diaChi;
    private String soDienThoai;
    private String email;
    private Date ngayDangKy;

    public Reader() {
    }

    public Reader(int docGiaId, String hoTen, String diaChi, String soDienThoai, String email, Date ngayDangKy) {
        this.docGiaId = docGiaId;
        this.hoTen = hoTen;
        this.diaChi = diaChi;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.ngayDangKy = ngayDangKy;
    }

    public int getDocGiaId() { return docGiaId; }
    public void setDocGiaId(int docGiaId) { this.docGiaId = docGiaId; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Date getNgayDangKy() { return ngayDangKy; }
    public void setNgayDangKy(Date ngayDangKy) { this.ngayDangKy = ngayDangKy; }
}

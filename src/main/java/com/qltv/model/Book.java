package com.qltv.model;

public class Book {
    private int sachId;
    private String tenSach;
    private String tenTacGia;
    private String tenNhaXuatBan;
    private String tenTheLoai;
    private String isbn;
    private int namXuatBan;
    private int soLuong;

    public Book() {
    }

    public Book(int sachId, String tenSach, String tenTacGia, String tenNhaXuatBan, String tenTheLoai, String isbn, int namXuatBan, int soLuong) {
        this.sachId = sachId;
        this.tenSach = tenSach;
        this.tenTacGia = tenTacGia;
        this.tenNhaXuatBan = tenNhaXuatBan;
        this.tenTheLoai = tenTheLoai;
        this.isbn = isbn;
        this.namXuatBan = namXuatBan;
        this.soLuong = soLuong;
    }

    public int getSachId() { return sachId; }
    public void setSachId(int sachId) { this.sachId = sachId; }

    public String getTenSach() { return tenSach; }
    public void setTenSach(String tenSach) { this.tenSach = tenSach; }

    public String getTenTacGia() { return tenTacGia; }
    public void setTenTacGia(String tenTacGia) { this.tenTacGia = tenTacGia; }

    public String getTenNhaXuatBan() { return tenNhaXuatBan; }
    public void setTenNhaXuatBan(String tenNhaXuatBan) { this.tenNhaXuatBan = tenNhaXuatBan; }

    public String getTenTheLoai() { return tenTheLoai; }
    public void setTenTheLoai(String tenTheLoai) { this.tenTheLoai = tenTheLoai; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public int getNamXuatBan() { return namXuatBan; }
    public void setNamXuatBan(int namXuatBan) { this.namXuatBan = namXuatBan; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
}

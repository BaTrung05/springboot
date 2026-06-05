package com.savora.datdoan.entity;

public class DonHangChiTiet {
    private int    chiTietId;
    private int    donHangId;
    private int    monAnId;
    private int    soLuong;
    private double donGia;

    // Thông tin join từ bảng tblMonAn (để hiển thị)
    private String tenMon;
    private String hinhAnh;

    // Phản hồi của admin từ tbldanhgia
    private String phanHoi;

    // Đánh dấu user đã đánh giá món này chưa (query từ DB)
    private boolean daDanhGia;

    public DonHangChiTiet() {}

    public int    getChiTietId()             { return chiTietId; }
    public void   setChiTietId(int v)        { this.chiTietId = v; }
    public int    getDonHangId()             { return donHangId; }
    public void   setDonHangId(int v)        { this.donHangId = v; }
    public int    getMonAnId()               { return monAnId; }
    public void   setMonAnId(int v)          { this.monAnId = v; }
    public int    getSoLuong()               { return soLuong; }
    public void   setSoLuong(int v)          { this.soLuong = v; }
    public double getDonGia()                { return donGia; }
    public void   setDonGia(double v)        { this.donGia = v; }
    public String getTenMon()                { return tenMon; }
    public void   setTenMon(String v)        { this.tenMon = v; }
    public String getHinhAnh()               { return hinhAnh; }
    public void   setHinhAnh(String v)       { this.hinhAnh = v; }
    public String getPhanHoi()               { return phanHoi; }
    public void   setPhanHoi(String v)       { this.phanHoi = v; }
    public boolean isDaDanhGia()             { return daDanhGia; }
    public void   setDaDanhGia(boolean v)    { this.daDanhGia = v; }

    public double getThanhTien() {
        return soLuong * donGia;
    }
}
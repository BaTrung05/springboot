package com.savora.datdoan.entity;

public class MonAn {
    private int monAnId;
    private String tenMon;
    private String moTa;
    private double donGia;
    private String hinhAnh;
    private boolean isActive;
    private int loaiMonId;
    private String tenLoaiMon;
    private boolean daDang;
    private String phongCachDaDang; // "Asia", "Europe", hoặc null nếu chưa đăng ở đâu

    public MonAn() {}

    public int getMonAnId() { return monAnId; }
    public void setMonAnId(int monAnId) { this.monAnId = monAnId; }

    public String getTenMon() { return tenMon; }
    public void setTenMon(String tenMon) { this.tenMon = tenMon; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }

    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean isActive) { this.isActive = isActive; }

    public int getLoaiMonId() { return loaiMonId; }
    public void setLoaiMonId(int loaiMonId) { this.loaiMonId = loaiMonId; }

    public String getTenLoaiMon() { return tenLoaiMon; }
    public void setTenLoaiMon(String tenLoaiMon) { this.tenLoaiMon = tenLoaiMon; }

    public boolean isDaDang() { return daDang; }
    public void setDaDang(boolean daDang) { this.daDang = daDang; }

    public String getPhongCachDaDang() { return phongCachDaDang; }
    public void setPhongCachDaDang(String phongCachDaDang) { this.phongCachDaDang = phongCachDaDang; }
}
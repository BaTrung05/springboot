package com.savora.datdoan.entity;

public class ThucDonChiTiet {
    private int maThucDon;
    private int monAnId;
    private String chuDe;
    private String phongCach;
    private boolean daDang;

    // Thêm thông tin JOIN từ tblMonAn để hiển thị
    private String tenMon;
    private double donGia;
    private String hinhAnh;
    private String tenLoaiMon;
    private int loaiMonId;

    public ThucDonChiTiet() {}

    public int getMaThucDon() { return maThucDon; }
    public void setMaThucDon(int maThucDon) { this.maThucDon = maThucDon; }

    public int getMonAnId() { return monAnId; }
    public void setMonAnId(int monAnId) { this.monAnId = monAnId; }

    public String getChuDe() { return chuDe; }
    public void setChuDe(String chuDe) { this.chuDe = chuDe; }

    public String getPhongCach() { return phongCach; }
    public void setPhongCach(String phongCach) { this.phongCach = phongCach; }

    public boolean isDaDang() { return daDang; }
    public void setDaDang(boolean daDang) { this.daDang = daDang; }

    public String getTenMon() { return tenMon; }
    public void setTenMon(String tenMon) { this.tenMon = tenMon; }

    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }

    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }

    public String getTenLoaiMon() { return tenLoaiMon; }
    public void setTenLoaiMon(String tenLoaiMon) { this.tenLoaiMon = tenLoaiMon; }

    public int getLoaiMonId() { return loaiMonId; }
    public void setLoaiMonId(int loaiMonId) { this.loaiMonId = loaiMonId; }
}
package com.savora.datdoan.entity;

public class ThucDon {
    private int maThucDon;
    private String tenThucDon;
    private String moTa;
    private boolean trangThai;

    public ThucDon() {}

    public int getMaThucDon() { return maThucDon; }
    public void setMaThucDon(int maThucDon) { this.maThucDon = maThucDon; }

    public String getTenThucDon() { return tenThucDon; }
    public void setTenThucDon(String tenThucDon) { this.tenThucDon = tenThucDon; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }
}
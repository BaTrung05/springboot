package com.savora.datdoan.entity;

/**
 * Model cho bảng tblPhongCach.
 */
public class PhongCach {
    private int    phongCachId;
    private String maPhongCach;   // key dùng trong DB, URL, JS: "Asia", "Europe", "NhatBan"…
    private String tenPhongCach;  // tên hiển thị: "Châu Á", "Châu Âu", "Nhật Bản"…
    private String icon;          // emoji: "🌏", "🏰", "🗾"…
    private int    thuTu;
    private int    trangThai;     // 1 = hiện

    // ── Getters / Setters ─────────────────────────────────────────────────
    public int    getPhongCachId()  { return phongCachId; }
    public void   setPhongCachId(int v)   { this.phongCachId = v; }

    public String getMaPhongCach()  { return maPhongCach; }
    public void   setMaPhongCach(String v){ this.maPhongCach = v; }

    public String getTenPhongCach() { return tenPhongCach; }
    public void   setTenPhongCach(String v){ this.tenPhongCach = v; }

    public String getIcon()         { return icon; }
    public void   setIcon(String v)       { this.icon = v; }

    public int    getThuTu()        { return thuTu; }
    public void   setThuTu(int v)         { this.thuTu = v; }

    public int    getTrangThai()    { return trangThai; }
    public void   setTrangThai(int v)     { this.trangThai = v; }
}
package com.savora.datdoan.entity;

import java.util.Date;

public class DanhMuc {

    private int    danhMucId;
    private String tenDanhMuc;
    private String moTa;
    private String hinhAnh;
    private int    soMon;
    private int    trangThai;   // 1 = Hiển thị, 0 = Ẩn
    private int    thuTu;
    private Date   ngayTao;

    // ── Constructors ──────────────────────────────────────────
    public DanhMuc() {}

    public DanhMuc(int danhMucId, String tenDanhMuc, String moTa,
                   String hinhAnh, int soMon, int trangThai, int thuTu) {
        this.danhMucId  = danhMucId;
        this.tenDanhMuc = tenDanhMuc;
        this.moTa       = moTa;
        this.hinhAnh    = hinhAnh;
        this.soMon      = soMon;
        this.trangThai  = trangThai;
        this.thuTu      = thuTu;
    }

    // ── Getters & Setters ─────────────────────────────────────
    public int    getDanhMucId()              { return danhMucId; }
    public void   setDanhMucId(int v)         { danhMucId = v; }

    public String getTenDanhMuc()             { return tenDanhMuc; }
    public void   setTenDanhMuc(String v)     { tenDanhMuc = v; }

    public String getMoTa()                   { return moTa; }
    public void   setMoTa(String v)           { moTa = v; }

    public String getHinhAnh()                { return hinhAnh; }
    public void   setHinhAnh(String v)        { hinhAnh = v; }

    public int    getSoMon()                  { return soMon; }
    public void   setSoMon(int v)             { soMon = v; }

    public int    getTrangThai()              { return trangThai; }
    public void   setTrangThai(int v)         { trangThai = v; }

    public int    getThuTu()                  { return thuTu; }
    public void   setThuTu(int v)             { thuTu = v; }

    public Date   getNgayTao()                { return ngayTao; }
    public void   setNgayTao(Date v)          { ngayTao = v; }

    /** Tiện ích: true nếu đang hiển thị */
    public boolean isHienThi() { return trangThai == 1; }
}
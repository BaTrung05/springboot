package com.savora.datdoan.entity;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class KhuyenMai {
    private int id;
    private String tenChienDich;
    private String maCode;
    private String moTa;

    // Loại giảm: "PERCENT" | "FIXED"
    private String loaiGiam;
    private BigDecimal giaTriGiam;
    private BigDecimal giamToiDa;          // null nếu FIXED

    // Điều kiện
    private BigDecimal donHangToiThieu;
    private Integer    tongLuotDung;       // null = không giới hạn
    private int        soLuotDaDung;
    private boolean    moiUserMot;
    private String     doiTuong;           // ALL | NEW | VIP

    // Thời gian
    private Timestamp ngayBatDau;
    private Timestamp ngayKetThuc;

    // Trạng thái: ACTIVE | PAUSED | ENDED
    private String    trangThai;
    private Timestamp ngayTao;

    // ── Constructors ──────────────────────────────────────────
    public KhuyenMai() {}

    // ── Getters & Setters ─────────────────────────────────────
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTenChienDich() { return tenChienDich; }
    public void setTenChienDich(String tenChienDich) { this.tenChienDich = tenChienDich; }

    public String getMaCode() { return maCode; }
    public void setMaCode(String maCode) { this.maCode = maCode; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getLoaiGiam() { return loaiGiam; }
    public void setLoaiGiam(String loaiGiam) { this.loaiGiam = loaiGiam; }

    public BigDecimal getGiaTriGiam() { return giaTriGiam; }
    public void setGiaTriGiam(BigDecimal giaTriGiam) { this.giaTriGiam = giaTriGiam; }

    public BigDecimal getGiamToiDa() { return giamToiDa; }
    public void setGiamToiDa(BigDecimal giamToiDa) { this.giamToiDa = giamToiDa; }

    public BigDecimal getDonHangToiThieu() { return donHangToiThieu; }
    public void setDonHangToiThieu(BigDecimal donHangToiThieu) { this.donHangToiThieu = donHangToiThieu; }

    public Integer getTongLuotDung() { return tongLuotDung; }
    public void setTongLuotDung(Integer tongLuotDung) { this.tongLuotDung = tongLuotDung; }

    public int getSoLuotDaDung() { return soLuotDaDung; }
    public void setSoLuotDaDung(int soLuotDaDung) { this.soLuotDaDung = soLuotDaDung; }

    public boolean isMoiUserMot() { return moiUserMot; }
    public void setMoiUserMot(boolean moiUserMot) { this.moiUserMot = moiUserMot; }

    public String getDoiTuong() { return doiTuong; }
    public void setDoiTuong(String doiTuong) { this.doiTuong = doiTuong; }

    public Timestamp getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(Timestamp ngayBatDau) { this.ngayBatDau = ngayBatDau; }

    public Timestamp getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(Timestamp ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public Timestamp getNgayTao() { return ngayTao; }
    public void setNgayTao(Timestamp ngayTao) { this.ngayTao = ngayTao; }

    // ── Helper: tính trạng thái hiển thị dựa vào thời gian thực ──
    public String getTrangThaiHienThi() {
        if ("PAUSED".equals(trangThai)) return "PAUSED";
        java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
        if (ngayBatDau != null && now.before(ngayBatDau)) return "UPCOMING";
        if (ngayKetThuc != null && now.after(ngayKetThuc)) return "ENDED";
        return trangThai; // ACTIVE
    }
}
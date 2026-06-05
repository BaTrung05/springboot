package com.savora.datdoan.entity;

import java.util.Date;

public class TaiKhoan {
    private int taiKhoanId;
    private String hoTen;
    private String email;
    private String matKhau;
    private String soDienThoai;
    private String diaChi;
    private String vaiTro;
    // ── THÊM MỚI ──
    private Date ngaySinh;
    private double tongChiTieu;
    private String hangThanhVien; // dong | bac | vang | kimcuong
    private HangThanhVien hangThanhVienObj; // object hạng từ DB (dùng cho Thymeleaf)

    public TaiKhoan() {}

    public TaiKhoan(int taiKhoanId, String hoTen, String email, String matKhau,
                    String soDienThoai, String diaChi, String vaiTro) {
        this.taiKhoanId = taiKhoanId;
        this.hoTen = hoTen;
        this.email = email;
        this.matKhau = matKhau;
        this.soDienThoai = soDienThoai;
        this.diaChi = diaChi;
        this.vaiTro = vaiTro;
    }

    // ── LOGIC TÍNH HẠNG ──
    public static String tinhHang(double tongChiTieu) {
        if (tongChiTieu >= 5_000_000) return "kimcuong";
        if (tongChiTieu >= 1_500_000) return "vang";
        if (tongChiTieu >= 500_000)   return "bac";
        return "dong";
    }

    public static double nguongTiepTheo(double tongChiTieu) {
        if (tongChiTieu < 500_000)   return 500_000;
        if (tongChiTieu < 1_500_000) return 1_500_000;
        if (tongChiTieu < 5_000_000) return 5_000_000;
        return 5_000_000;
    }

    // ── GETTERS & SETTERS CŨ (giữ nguyên) ──
    public int getTaiKhoanId() { return taiKhoanId; }
    public void setTaiKhoanId(int taiKhoanId) { this.taiKhoanId = taiKhoanId; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    // ── GETTERS & SETTERS MỚI ──
    public Date getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(Date ngaySinh) { this.ngaySinh = ngaySinh; }
    public double getTongChiTieu() { return tongChiTieu; }
    public void setTongChiTieu(double tongChiTieu) {
        this.tongChiTieu = tongChiTieu;
        this.hangThanhVien = tinhHang(tongChiTieu);
    }
    public String getHangThanhVien() { return hangThanhVien; }
    public void setHangThanhVien(String h) { this.hangThanhVien = h; }

    public HangThanhVien getHangThanhVienObj() { return hangThanhVienObj; }
    public void setHangThanhVienObj(HangThanhVien hangThanhVienObj) { this.hangThanhVienObj = hangThanhVienObj; }
}
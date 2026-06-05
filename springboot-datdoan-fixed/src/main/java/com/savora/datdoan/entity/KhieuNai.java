package com.savora.datdoan.entity;

import java.sql.Timestamp;

public class KhieuNai {
    private int khieuNaiId;
    private String maDonHang;
    private String tenKhachHang;
    private String loaiVanDe;   // Thiếu món | Sai món | Món bị nguội | Đóng gói kém | Giao hàng quá lâu | Khác
    private String moTa;
    private String hinhAnh;     // đường dẫn ảnh đính kèm (có thể null)
    private String trangThai;   // Chưa xử lý | Đang xử lý | Đã giải quyết | Đã đóng
    private Timestamp thoiGian;
    private String phanHoi;     // nội dung admin trả lời
    private Timestamp thoiGianPhanHoi;

    public KhieuNai() {}

    // ──────────── getters / setters ────────────
    public int getKhieuNaiId() { return khieuNaiId; }
    public void setKhieuNaiId(int khieuNaiId) { this.khieuNaiId = khieuNaiId; }

    public String getMaDonHang() { return maDonHang; }
    public void setMaDonHang(String maDonHang) { this.maDonHang = maDonHang; }

    public String getTenKhachHang() { return tenKhachHang; }
    public void setTenKhachHang(String tenKhachHang) { this.tenKhachHang = tenKhachHang; }

    public String getLoaiVanDe() { return loaiVanDe; }
    public void setLoaiVanDe(String loaiVanDe) { this.loaiVanDe = loaiVanDe; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public Timestamp getThoiGian() { return thoiGian; }
    public void setThoiGian(Timestamp thoiGian) { this.thoiGian = thoiGian; }

    public String getPhanHoi() { return phanHoi; }
    public void setPhanHoi(String phanHoi) { this.phanHoi = phanHoi; }

    public Timestamp getThoiGianPhanHoi() { return thoiGianPhanHoi; }
    public void setThoiGianPhanHoi(Timestamp thoiGianPhanHoi) { this.thoiGianPhanHoi = thoiGianPhanHoi; }

    /** Mã hiển thị dạng PH + 5 chữ số */
    public String getMaHienThi() {
        return String.format("PH%05d", khieuNaiId);
    }
}
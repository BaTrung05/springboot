package com.savora.datdoan.entity;

import java.sql.Timestamp;
import java.util.List;

public class DonHang {
    private int    donHangId;
    private int    taiKhoanId;
    private String tenKhach;
    private String sdt;
    private String diaChi;
    private String hinhThuc;
    private String ghiChu;
    private double tongTien;
    private int    trangThai;
    private Timestamp ngayCapNhat;
    private List<DonHangChiTiet> chiTietDonHang; // ← thêm

    public DonHang() {}

    public List<DonHangChiTiet> getChiTietDonHang()                  { return chiTietDonHang; }
    public void setChiTietDonHang(List<DonHangChiTiet> v)            { this.chiTietDonHang = v; }

    public Timestamp getNgayCapNhat()                                 { return ngayCapNhat; }
    public void setNgayCapNhat(Timestamp v)                           { this.ngayCapNhat = v; }

    public int getTaiKhoanId()                                        { return taiKhoanId; }
    public void setTaiKhoanId(int taiKhoanId)                        { this.taiKhoanId = taiKhoanId; }

    public int    getDonHangId()                                      { return donHangId; }
    public void   setDonHangId(int v)                                 { this.donHangId = v; }
    public String getTenKhach()                                       { return tenKhach; }
    public void   setTenKhach(String v)                               { this.tenKhach = v; }
    public String getSdt()                                            { return sdt; }
    public void   setSdt(String v)                                    { this.sdt = v; }
    public String getDiaChi()                                         { return diaChi; }
    public void   setDiaChi(String v)                                 { this.diaChi = v; }
    public String getHinhThuc()                                       { return hinhThuc; }
    public void   setHinhThuc(String v)                               { this.hinhThuc = v; }
    public String getGhiChu()                                         { return ghiChu; }
    public void   setGhiChu(String v)                                 { this.ghiChu = v; }
    public double getTongTien()                                       { return tongTien; }
    public void   setTongTien(double v)                               { this.tongTien = v; }
    public int    getTrangThai()                                      { return trangThai; }
    public void   setTrangThai(int v)                                 { this.trangThai = v; }

    public String getStatusLabel() {
        switch (trangThai) {
            case 0: return "Chờ xác nhận";
            case 1: return "Đang chế biến";
            case 2: return "Đang giao";
            case 3: return "Hoàn thành";
            case 4: return "Đã hủy";
            default: return "Không xác định";
        }
    }

    public String getStatusClass() {
        switch (trangThai) {
            case 0: return "status-pending";
            case 1: return "status-cooking";
            case 2: return "status-shipping";
            case 3: return "status-done";
            case 4: return "status-cancelled";
            default: return "";
        }
    }
}
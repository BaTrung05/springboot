package com.savora.datdoan.entity;

import java.sql.Timestamp;

public class DanhGia {
    private int     danhGiaId;
    private int     taiKhoanId;
    private int     monAnId;
    private int     donHangId;
    private int     soSao;
    private String  noiDung;
    private String  phanHoi;
    private Timestamp thoiGian;
    private int     trangThai;

    // ── Thông tin JOIN (không lưu DB)
    private String hoTen;       // từ taikhoan
    private String email;
    private String tenMon;      // từ tblMonAn
    private String hinhAnh;

    public DanhGia() {}

    // ── Getters & Setters
    public int     getDanhGiaId()   { return danhGiaId; }
    public void    setDanhGiaId(int v) { this.danhGiaId = v; }

    public int     getTaiKhoanId()  { return taiKhoanId; }
    public void    setTaiKhoanId(int v) { this.taiKhoanId = v; }

    public int     getMonAnId()     { return monAnId; }
    public void    setMonAnId(int v) { this.monAnId = v; }

    public int     getDonHangId()   { return donHangId; }
    public void    setDonHangId(int v) { this.donHangId = v; }

    public int     getSoSao()       { return soSao; }
    public void    setSoSao(int v)  { this.soSao = v; }

    public String  getNoiDung()     { return noiDung; }
    public void    setNoiDung(String v) { this.noiDung = v; }

    public String  getPhanHoi()     { return phanHoi; }
    public void    setPhanHoi(String v) { this.phanHoi = v; }

    public Timestamp getThoiGian()  { return thoiGian; }
    public void    setThoiGian(Timestamp v) { this.thoiGian = v; }

    public int     getTrangThai()   { return trangThai; }
    public void    setTrangThai(int v) { this.trangThai = v; }

    public String  getHoTen()       { return hoTen; }
    public void    setHoTen(String v) { this.hoTen = v; }

    public String  getEmail()       { return email; }
    public void    setEmail(String v) { this.email = v; }

    public String  getTenMon()      { return tenMon; }
    public void    setTenMon(String v) { this.tenMon = v; }

    public String  getHinhAnh()     { return hinhAnh; }
    public void    setHinhAnh(String v) { this.hinhAnh = v; }
}
package com.savora.datdoan.entity;

import java.time.LocalDateTime;
import java.util.List;

public class NhanVien {
    private int id;
    private String hoTen;
    private String email;
    private String matKhau;
    private int trangThai; // 1 = hoạt động, 0 = khoá
    private LocalDateTime ngayTao;
    private List<String> danhSachQuyen; // ["monan","donhang","tinnhan",...]

    public NhanVien() {}

    // ── Getters / Setters ──────────────────────────────────────────────────
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }

    public int getTrangThai() { return trangThai; }
    public void setTrangThai(int trangThai) { this.trangThai = trangThai; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

    public List<String> getDanhSachQuyen() { return danhSachQuyen; }
    public void setDanhSachQuyen(List<String> danhSachQuyen) { this.danhSachQuyen = danhSachQuyen; }

    /** Tiện ích: kiểm tra nhân viên có quyền truy cập trang không */
    public boolean hasQuyen(String trang) {
        return danhSachQuyen != null && danhSachQuyen.contains(trang);
    }
}
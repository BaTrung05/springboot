package com.savora.datdoan.service;

import com.savora.datdoan.entity.TaiKhoan;
import com.savora.datdoan.repository.TaiKhoanDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class TaiKhoanService {
    @Autowired private TaiKhoanDAO     taiKhoanDAO;
    @Autowired private PasswordEncoder passwordEncoder;

    // ── SỬA: lấy TaiKhoan theo tên, rồi check bcrypt ──
    public TaiKhoan dangNhap(String hoTen, String matKhau) {
        TaiKhoan tk = taiKhoanDAO.dangNhap(hoTen); // chỉ truyền hoTen
        if (tk == null) return null;
        // So sánh bcrypt
        if (!passwordEncoder.matches(matKhau, tk.getMatKhau())) return null;
        return tk;
    }

    public TaiKhoan getById(int id) { return taiKhoanDAO.getById(id); }
    public boolean dangKy(TaiKhoan tk) { return taiKhoanDAO.dangKy(tk); }
    public boolean tenTonTai(String hoTen) { return taiKhoanDAO.tenTonTai(hoTen); }

    public boolean capNhatThongTin(int id, String hoTen, String sdt, String diaChi, String email, String ngaySinh, String anhDaiDien) {
        return taiKhoanDAO.capNhatThongTin(id, hoTen, sdt, diaChi, email, ngaySinh, anhDaiDien);
    }

    public int resetMatKhau(String hoTen, String soDienThoai, String matKhauMoi) {
        return taiKhoanDAO.resetMatKhau(hoTen, soDienThoai, matKhauMoi);
    }

    // ── SỬA: check bcrypt matKhauCu, rồi encode matKhauMoi trước khi lưu ──
    public int doiMatKhau(int id, String matKhauCu, String matKhauMoi) {
        TaiKhoan tk = taiKhoanDAO.getForPasswordCheck(id);
        if (tk == null) return 2;
        if (!passwordEncoder.matches(matKhauCu, tk.getMatKhau())) return -1; // sai mật khẩu cũ
        String encoded = passwordEncoder.encode(matKhauMoi);
        return taiKhoanDAO.updateMatKhau(id, encoded);
    }
}
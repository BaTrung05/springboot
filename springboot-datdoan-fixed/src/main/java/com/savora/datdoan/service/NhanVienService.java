package com.savora.datdoan.service;

import com.savora.datdoan.entity.NhanVien;
import com.savora.datdoan.repository.NhanVienDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NhanVienService {

    @Autowired
    private NhanVienDAO nhanVienDAO;

    // Nếu dự án chưa có BCrypt, dùng plain hash — cậu có thể đổi lại
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public List<NhanVien> getAll() {
        return nhanVienDAO.findAll();
    }

    public NhanVien getById(int id) {
        return nhanVienDAO.findById(id);
    }

    /**
     * Đăng nhập nhân viên:
     * trả về NhanVien nếu đúng email + mật khẩu + đang hoạt động,
     * ngược lại trả null.
     */
    public NhanVien login(String hoTen, String matKhau) {
        NhanVien nv = nhanVienDAO.findByHoTen(hoTen);
        if (nv == null) return null;
        if (nv.getTrangThai() != 1) return null; // tài khoản bị khoá
        if (!encoder.matches(matKhau, nv.getMatKhau())) return null;
        return nv;
    }

    /**
     * Tạo tài khoản nhân viên mới.
     * Trả về thông báo lỗi (String) nếu có vấn đề, hoặc null nếu thành công.
     */
    public String taoTaiKhoan(String hoTen, String email, String matKhau, List<String> quyenList) {
        if (hoTen == null || hoTen.isBlank()) return "Họ tên không được để trống";
        if (email == null || email.isBlank()) return "Email không được để trống";
        if (matKhau == null || matKhau.length() < 6) return "Mật khẩu phải có ít nhất 6 ký tự";
        if (nhanVienDAO.emailExists(email)) return "Email này đã được sử dụng";

        NhanVien nv = new NhanVien();
        nv.setHoTen(hoTen.trim());
        nv.setEmail(email.trim().toLowerCase());
        nv.setMatKhau(encoder.encode(matKhau));
        nv.setDanhSachQuyen(quyenList);

        boolean ok = nhanVienDAO.insert(nv);
        return ok ? null : "Lỗi hệ thống, vui lòng thử lại";
    }

    /**
     * Cập nhật thông tin + quyền nhân viên.
     */
    public String capNhat(int id, String hoTen, String email, int trangThai, List<String> quyenList) {
        if (hoTen == null || hoTen.isBlank()) return "Họ tên không được để trống";
        if (email == null || email.isBlank()) return "Email không được để trống";

        NhanVien existing = nhanVienDAO.findByEmail(email);
        if (existing != null && existing.getId() != id) return "Email này đã được sử dụng";

        NhanVien nv = new NhanVien();
        nv.setId(id);
        nv.setHoTen(hoTen.trim());
        nv.setEmail(email.trim().toLowerCase());
        nv.setTrangThai(trangThai);
        nv.setDanhSachQuyen(quyenList);

        boolean ok = nhanVienDAO.update(nv);
        return ok ? null : "Lỗi hệ thống, vui lòng thử lại";
    }

    /**
     * Đổi mật khẩu nhân viên (admin thực hiện).
     */
    public String doiMatKhau(int id, String matKhauMoi) {
        if (matKhauMoi == null || matKhauMoi.length() < 6) return "Mật khẩu phải có ít nhất 6 ký tự";
        boolean ok = nhanVienDAO.updateMatKhau(id, encoder.encode(matKhauMoi));
        return ok ? null : "Lỗi hệ thống";
    }

    public boolean khoaTaiKhoan(int id) { return nhanVienDAO.updateTrangThai(id, 0); }
    public boolean moKhoaTaiKhoan(int id) { return nhanVienDAO.updateTrangThai(id, 1); }
    public boolean xoa(int id) { return nhanVienDAO.delete(id); }
}
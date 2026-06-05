package com.savora.datdoan.security;

import com.savora.datdoan.entity.NhanVien;
import com.savora.datdoan.entity.TaiKhoan;
import com.savora.datdoan.repository.NhanVienDAO;
import com.savora.datdoan.repository.TaiKhoanDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

/**
 * Spring Security gọi loadUserByUsername() khi người dùng đăng nhập.
 * Tìm trong bảng taikhoan trước (theo hoTen), nếu không có thì tìm trong nhan_vien (theo email).
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired private TaiKhoanDAO taiKhoanDAO;
    @Autowired private NhanVienDAO nhanVienDAO;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("=== LOGIN ATTEMPT: [" + username + "]");

        TaiKhoan tk = null;
        try {
            tk = taiKhoanDAO.findByHoTen(username);
        } catch (Exception e) {
            System.out.println("=== TaiKhoan ERROR: " + e.getMessage());
        }
        System.out.println("=== TaiKhoan found: " + tk);
        if (tk != null) return new CustomUserDetails(tk);

        NhanVien nv = null;
        try {
            nv = nhanVienDAO.findByHoTen(username);
        } catch (Exception e) {
            System.out.println("=== NhanVien ERROR: " + e.getMessage());
        }
        System.out.println("=== NhanVien found: " + nv);
        if (nv != null) return new CustomUserDetails(nv);

        throw new UsernameNotFoundException("Không tìm thấy: " + username);
    }
}
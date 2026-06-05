package com.savora.datdoan.security;

import com.savora.datdoan.entity.NhanVien;
import com.savora.datdoan.entity.TaiKhoan;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Wrapper chung cho cả TaiKhoan (admin/khachhang) và NhanVien.
 * Spring Security sẽ dùng class này để xác thực + phân quyền.
 */
public class CustomUserDetails implements UserDetails {

	private final String username;
    private final String matKhau;
    private final boolean enabled;
    private final List<GrantedAuthority> authorities;

    // Giữ object gốc để lấy thêm thông tin khi cần
    private final TaiKhoan taiKhoan;   // null nếu là nhân viên
    private final NhanVien nhanVien;   // null nếu là tài khoản thường

    // ── Constructor cho TaiKhoan (admin / khachhang) ──────────────────────
    public CustomUserDetails(TaiKhoan tk) {
        this.taiKhoan  = tk;
        this.nhanVien  = null;
        this.username = tk.getHoTen();
        this.matKhau   = tk.getMatKhau();
        this.enabled   = true;

        List<GrantedAuthority> auths = new ArrayList<>();
        // vaiTro: "admin" → ROLE_ADMIN, "khachhang" → ROLE_KHACHHANG
        // Map vaiTro từ DB → ROLE chuẩn
        // DB: "user"/"khachhang" → KHACHHANG | "admin" → ADMIN
        String vaiTro = tk.getVaiTro() != null ? tk.getVaiTro().toLowerCase() : "user";
        String role;
        switch (vaiTro) {
            case "admin":      role = "ADMIN";      break;
            case "nhanvien":   role = "NHANVIEN";   break;
            case "khachhang":  role = "KHACHHANG";  break;
            default:           role = "KHACHHANG";  break; // "user" và các giá trị khác
        }
        auths.add(new SimpleGrantedAuthority("ROLE_" + role));
        this.authorities = auths;
    }

    // ── Constructor cho NhanVien ───────────────────────────────────────────
    public CustomUserDetails(NhanVien nv) {
        this.nhanVien  = nv;
        this.taiKhoan  = null;
        this.username = nv.getHoTen();
        this.matKhau   = nv.getMatKhau();
        this.enabled   = nv.getTrangThai() == 1;

        List<GrantedAuthority> auths = new ArrayList<>();
        auths.add(new SimpleGrantedAuthority("ROLE_NHANVIEN"));

        // Thêm authority riêng cho từng quyền: QUYEN_donhang, QUYEN_tinnhan ...
        if (nv.getDanhSachQuyen() != null) {
            for (String trang : nv.getDanhSachQuyen()) {
                auths.add(new SimpleGrantedAuthority("QUYEN_" + trang));
            }
        }
        this.authorities = auths;
    }

    // ── UserDetails interface ──────────────────────────────────────────────
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public String getPassword()   { return matKhau; }
    @Override public String getUsername() { return username; }
    @Override public boolean isEnabled()    { return enabled; }
    @Override public boolean isAccountNonExpired()    { return true; }
    @Override public boolean isAccountNonLocked()     { return enabled; }
    @Override public boolean isCredentialsNonExpired(){ return true; }

    // ── Tiện ích lấy object gốc ───────────────────────────────────────────
    public TaiKhoan getTaiKhoan() { return taiKhoan; }
    public NhanVien getNhanVien() { return nhanVien; }
    public boolean isAdmin()     { return hasRole("ROLE_ADMIN"); }
    public boolean isNhanVien()  { return hasRole("ROLE_NHANVIEN"); }

    public boolean hasQuyen(String trang) {
        return authorities.stream()
                .anyMatch(a -> a.getAuthority().equals("QUYEN_" + trang));
    }

    private boolean hasRole(String role) {
        return authorities.stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }

    // Tên hiển thị
    public String getHoTen() {
        if (taiKhoan != null) return taiKhoan.getHoTen();
        if (nhanVien != null) return nhanVien.getHoTen();
        return username;
    }
}
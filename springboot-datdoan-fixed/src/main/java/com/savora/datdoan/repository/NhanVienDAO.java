package com.savora.datdoan.repository;

import com.savora.datdoan.entity.NhanVien;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

@Repository
public class NhanVienDAO {

    @Value("${spring.datasource.url}")
    private String dbUrl;
    @Value("${spring.datasource.username}")
    private String dbUser;
    @Value("${spring.datasource.password}")
    private String dbPass;

    private Connection getConn() throws SQLException {
        return DriverManager.getConnection(dbUrl, dbUser, dbPass);
    }

    // ── Lấy tất cả nhân viên (kèm quyền) ─────────────────────────────────
    public List<NhanVien> findAll() {
        List<NhanVien> list = new ArrayList<>();
        String sql = "SELECT * FROM nhan_vien ORDER BY ngay_tao DESC";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                NhanVien nv = map(rs);
                nv.setDanhSachQuyen(findQuyenByNhanVienId(c, nv.getId()));
                list.add(nv);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── Tìm theo ID ───────────────────────────────────────────────────────
    public NhanVien findById(int id) {
        String sql = "SELECT * FROM nhan_vien WHERE id = ?";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    NhanVien nv = map(rs);
                    nv.setDanhSachQuyen(findQuyenByNhanVienId(c, id));
                    return nv;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── Tìm theo họ tên (dùng để đăng nhập) ──────────────────────────────
    public NhanVien findByHoTen(String hoTen) {
        String sql = "SELECT * FROM nhan_vien WHERE ho_ten = ?";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hoTen);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    NhanVien nv = map(rs);
                    nv.setDanhSachQuyen(findQuyenByNhanVienId(c, nv.getId()));
                    return nv;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── Tìm theo email (dùng để đăng nhập) ───────────────────────────────
    public NhanVien findByEmail(String email) {
        String sql = "SELECT * FROM nhan_vien WHERE email = ?";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    NhanVien nv = map(rs);
                    nv.setDanhSachQuyen(findQuyenByNhanVienId(c, nv.getId()));
                    return nv;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── Tạo nhân viên mới ────────────────────────────────────────────────
    public boolean insert(NhanVien nv) {
        String sql = "INSERT INTO nhan_vien (ho_ten, email, mat_khau, trang_thai, ngay_tao) VALUES (?,?,?,1,NOW())";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nv.getHoTen());
            ps.setString(2, nv.getEmail());
            ps.setString(3, nv.getMatKhau());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int newId = keys.getInt(1);
                    saveQuyen(c, newId, nv.getDanhSachQuyen());
                }
            }
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ── Cập nhật thông tin nhân viên ──────────────────────────────────────
    public boolean update(NhanVien nv) {
        String sql = "UPDATE nhan_vien SET ho_ten=?, email=?, trang_thai=? WHERE id=?";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nv.getHoTen());
            ps.setString(2, nv.getEmail());
            ps.setInt(3, nv.getTrangThai());
            ps.setInt(4, nv.getId());
            ps.executeUpdate();
            // Cập nhật quyền: xoá cũ → thêm mới
            deleteQuyen(c, nv.getId());
            saveQuyen(c, nv.getId(), nv.getDanhSachQuyen());
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ── Đổi mật khẩu ─────────────────────────────────────────────────────
    public boolean updateMatKhau(int id, String matKhauHash) {
        String sql = "UPDATE nhan_vien SET mat_khau=? WHERE id=?";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, matKhauHash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ── Khoá / Mở khoá ───────────────────────────────────────────────────
    public boolean updateTrangThai(int id, int trangThai) {
        String sql = "UPDATE nhan_vien SET trang_thai=? WHERE id=?";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, trangThai);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ── Xoá nhân viên ────────────────────────────────────────────────────
    public boolean delete(int id) {
        try (Connection c = getConn()) {
            deleteQuyen(c, id);
            PreparedStatement ps = c.prepareStatement("DELETE FROM nhan_vien WHERE id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ── Email đã tồn tại chưa ─────────────────────────────────────────────
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM nhan_vien WHERE email=?";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ── PRIVATE HELPERS ────────────────────────────────────────────────────
    private NhanVien map(ResultSet rs) throws SQLException {
        NhanVien nv = new NhanVien();
        nv.setId(rs.getInt("id"));
        nv.setHoTen(rs.getString("ho_ten"));
        nv.setEmail(rs.getString("email"));
        nv.setMatKhau(rs.getString("mat_khau"));
        nv.setTrangThai(rs.getInt("trang_thai"));
        Timestamp ts = rs.getTimestamp("ngay_tao");
        if (ts != null) nv.setNgayTao(ts.toLocalDateTime());
        return nv;
    }

    private List<String> findQuyenByNhanVienId(Connection c, int nhanVienId) throws SQLException {
        List<String> list = new ArrayList<>();
        PreparedStatement ps = c.prepareStatement(
            "SELECT trang FROM nhan_vien_quyen WHERE nhan_vien_id=?");
        ps.setInt(1, nhanVienId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) list.add(rs.getString("trang"));
        return list;
    }

    private void saveQuyen(Connection c, int nhanVienId, List<String> quyenList) throws SQLException {
        if (quyenList == null || quyenList.isEmpty()) return;
        PreparedStatement ps = c.prepareStatement(
            "INSERT IGNORE INTO nhan_vien_quyen (nhan_vien_id, trang) VALUES (?,?)");
        for (String trang : quyenList) {
            ps.setInt(1, nhanVienId);
            ps.setString(2, trang);
            ps.addBatch();
        }
        ps.executeBatch();
    }

    private void deleteQuyen(Connection c, int nhanVienId) throws SQLException {
        PreparedStatement ps = c.prepareStatement(
            "DELETE FROM nhan_vien_quyen WHERE nhan_vien_id=?");
        ps.setInt(1, nhanVienId);
        ps.executeUpdate();
    }
}
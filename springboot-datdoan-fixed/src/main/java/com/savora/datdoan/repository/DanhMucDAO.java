package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.DanhMuc;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DanhMucDAO {

    // ── Lấy tất cả danh mục (kể cả ẩn) ──────────────────────
    public List<DanhMuc> getAll() {
        List<DanhMuc> list = new ArrayList<>();
        String sql = "SELECT * FROM tblDanhMuc ORDER BY ThuTu ASC, DanhMucId ASC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── Lấy chỉ danh mục đang Hiển thị (dùng cho trang khách hàng) ──
    public List<DanhMuc> getDanhMucHienThi() {
        List<DanhMuc> list = new ArrayList<>();
        String sql = "SELECT * FROM tblDanhMuc WHERE TrangThai = 1 ORDER BY ThuTu ASC, DanhMucId ASC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── Lấy theo ID ──────────────────────────────────────────
    public DanhMuc getById(int id) {
        String sql = "SELECT * FROM tblDanhMuc WHERE DanhMucId = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // ── Thêm mới ─────────────────────────────────────────────
    public boolean insert(DanhMuc dm) {
        String sql = "INSERT INTO tblDanhMuc (TenDanhMuc, MoTa, HinhAnh, TrangThai, ThuTu) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dm.getTenDanhMuc());
            ps.setString(2, dm.getMoTa());
            ps.setString(3, dm.getHinhAnh());
            ps.setInt   (4, dm.getTrangThai());
            ps.setInt   (5, dm.getThuTu());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Cập nhật ─────────────────────────────────────────────
    public boolean update(DanhMuc dm) {
        String sql = "UPDATE tblDanhMuc SET TenDanhMuc=?, MoTa=?, HinhAnh=?, TrangThai=?, ThuTu=? " +
                     "WHERE DanhMucId=?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dm.getTenDanhMuc());
            ps.setString(2, dm.getMoTa());
            ps.setString(3, dm.getHinhAnh());
            ps.setInt   (4, dm.getTrangThai());
            ps.setInt   (5, dm.getThuTu());
            ps.setInt   (6, dm.getDanhMucId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Đổi trạng thái Hiển thị / Ẩn ────────────────────────
    public boolean doiTrangThai(int id, int trangThai) {
        String sql = "UPDATE tblDanhMuc SET TrangThai=? WHERE DanhMucId=?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trangThai);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Xóa ──────────────────────────────────────────────────
    public boolean delete(int id) {
        String sql = "DELETE FROM tblDanhMuc WHERE DanhMucId=?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Cập nhật số món trong danh mục (tự động tính lại) ────
    public void capNhatSoMon(int danhMucId) {
        String sql = "UPDATE tblDanhMuc SET SoMon = " +
                     "(SELECT COUNT(DISTINCT m.MonAnId) FROM tblMonAn m " +
                     " JOIN tblthucdonchitiet t ON m.MonAnId = t.MonAnId " +
                     " WHERE m.LoaiMonId = ? AND m.IsActive = 1 AND t.DaDang = 1) " +
                     "WHERE DanhMucId = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, danhMucId);
            ps.setInt(2, danhMucId);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ── Đếm tổng ─────────────────────────────────────────────
    public int demTong() {
        String sql = "SELECT COUNT(*) FROM tblDanhMuc";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    // ── Helper map ResultSet → DanhMuc ───────────────────────
    private DanhMuc mapRow(ResultSet rs) throws SQLException {
        DanhMuc dm = new DanhMuc();
        dm.setDanhMucId (rs.getInt   ("DanhMucId"));
        dm.setTenDanhMuc(rs.getString("TenDanhMuc"));
        dm.setMoTa      (rs.getString("MoTa"));
        dm.setHinhAnh   (rs.getString("HinhAnh"));
        dm.setSoMon     (rs.getInt   ("SoMon"));
        dm.setTrangThai (rs.getInt   ("TrangThai"));
        dm.setThuTu     (rs.getInt   ("ThuTu"));
        dm.setNgayTao   (rs.getTimestamp("NgayTao"));
        return dm;
    }
}
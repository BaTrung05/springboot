package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.HangThanhVien;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO cho bảng tblHangThanhVien
 * Đặt file tại: src/main/java/dao/HangThanhVienDAO.java
 */
@Repository
public class HangThanhVienDAO {

    // ── Lấy tất cả hạng (kèm số khách) ────────────────────────────────────
    public List<HangThanhVien> getAll() {
        return getAllSimple();
    }

    /** Lấy tất cả hạng — đọc xong rs rồi mới đếm soKhach (tránh conflict connection) */
    public List<HangThanhVien> getAllSimple() {
        String sql = "SELECT * FROM tblHangThanhVien ORDER BY ThuTu";
        List<HangThanhVien> list = new ArrayList<>();

        // Bước 1: đọc toàn bộ danh sách, đóng ResultSet trước
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) { e.printStackTrace(); }

        // Bước 2: đếm soKhach sau khi rs đã đóng, dùng connection mới
        for (HangThanhVien h : list) {
            h.setSoKhach(demSoKhach(h, list));
        }
        return list;
    }

    /** Đếm số khách thuộc hạng này — dùng connection riêng, nhận list sẵn có */
    private int demSoKhach(HangThanhVien hang, List<HangThanhVien> allHang) {
        try (Connection con = new DBContext().getConnection()) {
            // Lấy danh sách ngưỡng từ list đã có, không cần query thêm
            List<Double> nguongs = new ArrayList<>();
            for (HangThanhVien h : allHang) nguongs.add(h.getDieuKienChi());
            nguongs.sort(Double::compareTo);

            double min = hang.getDieuKienChi();
            double max = -1;
            for (double ng : nguongs) {
                if (ng > min) { max = ng; break; }
            }

            String sql;
            if (hang.isLaMacDinh()) {
                double nguongKe = nguongs.stream().filter(n -> n > 0)
                    .mapToDouble(Double::doubleValue).min().orElse(Double.MAX_VALUE);
                sql = "SELECT COUNT(*) FROM taikhoan t WHERE t.vaiTro='user' " +
                      "AND COALESCE((SELECT SUM(CASE WHEN TrangThai=3 THEN TongTien ELSE 0 END) " +
                      "              FROM tblDonHang WHERE TaiKhoanId=t.id),0) < " + nguongKe;
            } else if (max < 0) {
                sql = "SELECT COUNT(*) FROM taikhoan t WHERE t.vaiTro='user' " +
                      "AND COALESCE((SELECT SUM(CASE WHEN TrangThai=3 THEN TongTien ELSE 0 END) " +
                      "              FROM tblDonHang WHERE TaiKhoanId=t.id),0) >= " + min;
            } else {
                sql = "SELECT COUNT(*) FROM taikhoan t WHERE t.vaiTro='user' " +
                      "AND COALESCE((SELECT SUM(CASE WHEN TrangThai=3 THEN TongTien ELSE 0 END) " +
                      "              FROM tblDonHang WHERE TaiKhoanId=t.id),0) >= " + min +
                      " AND COALESCE((SELECT SUM(CASE WHEN TrangThai=3 THEN TongTien ELSE 0 END) " +
                      "              FROM tblDonHang WHERE TaiKhoanId=t.id),0) < " + max;
            }

            try (PreparedStatement ps3 = con.prepareStatement(sql);
                 ResultSet rs3 = ps3.executeQuery()) {
                return rs3.next() ? rs3.getInt(1) : 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // ── Lấy theo ID ────────────────────────────────────────────────────────
    public HangThanhVien getById(int hangId) {
        String sql = "SELECT * FROM tblHangThanhVien WHERE HangId = ?";
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, hangId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // ── Thêm mới ───────────────────────────────────────────────────────────
    public boolean insert(HangThanhVien h) {
        String sql = "INSERT INTO tblHangThanhVien " +
                     "(TenHang, Icon, MoTa, DieuKienChi, DieuKienDon, QuyenLoi, LaMacDinh, TrangThai, ThuTu) " +
                     "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, h.getTenHang());
            ps.setString(2, h.getIcon());
            ps.setString(3, h.getMoTa());
            ps.setDouble(4, h.getDieuKienChi());
            ps.setInt(5, h.getDieuKienDon());
            ps.setString(6, h.getQuyenLoi());
            ps.setBoolean(7, h.isLaMacDinh());
            ps.setString(8, h.getTrangThai() != null ? h.getTrangThai() : "active");
            ps.setInt(9, h.getThuTu());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Cập nhật ───────────────────────────────────────────────────────────
    public boolean update(HangThanhVien h) {
        String sql = "UPDATE tblHangThanhVien SET " +
                     "TenHang=?, Icon=?, MoTa=?, DieuKienChi=?, DieuKienDon=?, " +
                     "QuyenLoi=?, LaMacDinh=?, TrangThai=?, ThuTu=? " +
                     "WHERE HangId=?";
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, h.getTenHang());
            ps.setString(2, h.getIcon());
            ps.setString(3, h.getMoTa());
            ps.setDouble(4, h.getDieuKienChi());
            ps.setInt(5, h.getDieuKienDon());
            ps.setString(6, h.getQuyenLoi());
            ps.setBoolean(7, h.isLaMacDinh());
            ps.setString(8, h.getTrangThai());
            ps.setInt(9, h.getThuTu());
            ps.setInt(10, h.getHangId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Xóa ────────────────────────────────────────────────────────────────
    public boolean delete(int hangId) {
        String sql = "DELETE FROM tblHangThanhVien WHERE HangId=? AND LaMacDinh=0";
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, hangId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Đổi trạng thái ─────────────────────────────────────────────────────
    public boolean doiTrangThai(int hangId, String trangThai) {
        String sql = "UPDATE tblHangThanhVien SET TrangThai=? WHERE HangId=?";
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setInt(2, hangId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Tổng số hạng / tổng khách ──────────────────────────────────────────
    public int demTongHang() {
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM tblHangThanhVien");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public int demTongKhachTheoHang() {
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT COUNT(*) FROM taikhoan WHERE vaiTro='user'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    // ── Lấy hạng phù hợp với khách (dùng cho trang tài khoản) ────────────
    public HangThanhVien getHangCuaKhach(double tongChiTieu) {
        String sql =
            "SELECT * FROM tblHangThanhVien " +
            "WHERE TrangThai='active' " +
            "  AND (" +
            "    (LaMacDinh = 1) " +
            "    OR " +
            "    (LaMacDinh = 0 AND DieuKienChi > 0 AND DieuKienChi <= ?) " +
            "  ) " +
            "ORDER BY " +
            "  CASE WHEN LaMacDinh=0 AND DieuKienChi <= ? THEN 1 ELSE 2 END ASC, " +
            "  ThuTu DESC " +
            "LIMIT 1";
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, tongChiTieu);
            ps.setDouble(2, tongChiTieu);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    /** Lấy hạng tiếp theo (để hiển thị tiến độ) */
    public HangThanhVien getHangTiepTheo(double tongChiTieu) {
        String sql = "SELECT * FROM tblHangThanhVien " +
                     "WHERE DieuKienChi > ? AND DieuKienChi > 0 " +
                     "  AND LaMacDinh = 0 AND TrangThai='active' " +
                     "ORDER BY DieuKienChi ASC LIMIT 1";
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, tongChiTieu);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // ── mapRow ─────────────────────────────────────────────────────────────
    private HangThanhVien mapRow(ResultSet rs) throws SQLException {
        HangThanhVien h = new HangThanhVien();
        h.setHangId(rs.getInt("HangId"));
        h.setTenHang(rs.getString("TenHang"));
        h.setIcon(rs.getString("Icon"));
        h.setMoTa(rs.getString("MoTa"));
        h.setDieuKienChi(rs.getDouble("DieuKienChi"));
        h.setDieuKienDon(rs.getInt("DieuKienDon"));
        h.setQuyenLoi(rs.getString("QuyenLoi"));
        h.setLaMacDinh(rs.getBoolean("LaMacDinh"));
        h.setTrangThai(rs.getString("TrangThai"));
        h.setThuTu(rs.getInt("ThuTu"));
        return h;
    }
}
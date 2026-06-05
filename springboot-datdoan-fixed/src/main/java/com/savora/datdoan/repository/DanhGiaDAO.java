package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.DanhGia;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.*;

@Repository
public class DanhGiaDAO {

    // ── Lấy tất cả đánh giá (kèm thông tin khách + món)
    public List<DanhGia> getAll(String keyword, String soSao, String trangThai) {
        List<DanhGia> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT dg.*, tk.hoTen, tk.email, m.TenMon, m.HinhAnh " +
            "FROM tbldanhgia dg " +
            "JOIN taikhoan tk ON dg.TaiKhoanId = tk.id " +
            "JOIN tblmonan  m  ON dg.MonAnId   = m.MonAnId " +
            "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (tk.hoTen LIKE ? OR m.TenMon LIKE ? OR dg.NoiDung LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw); params.add(kw); params.add(kw);
        }
        if (soSao != null && !soSao.isEmpty()) {
            sql.append("AND dg.SoSao = ? ");
            params.add(Integer.parseInt(soSao));
        }
        if (trangThai != null && !trangThai.isEmpty()) {
            sql.append("AND dg.TrangThai = ? ");
            params.add(Integer.parseInt(trangThai));
        }
        sql.append("ORDER BY dg.ThoiGian DESC");

        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++)
                ps.setObject(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── Lấy 1 đánh giá theo ID
    public DanhGia getById(int id) {
        String sql =
            "SELECT dg.*, tk.hoTen, tk.email, m.TenMon, m.HinhAnh " +
            "FROM tbldanhgia dg " +
            "JOIN taikhoan tk ON dg.TaiKhoanId = tk.id " +
            "JOIN tblmonan  m  ON dg.MonAnId   = m.MonAnId " +
            "WHERE dg.DanhGiaId = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // ── Lấy tất cả đánh giá của 1 món (hiện, kèm tên khách)
    public List<DanhGia> getByMonAnId(int monAnId) {
        List<DanhGia> list = new ArrayList<>();
        String sql =
            "SELECT dg.*, tk.hoTen, tk.email, m.TenMon, m.HinhAnh " +
            "FROM tbldanhgia dg " +
            "JOIN taikhoan tk ON dg.TaiKhoanId = tk.id " +
            "JOIN tblmonan  m  ON dg.MonAnId   = m.MonAnId " +
            "WHERE dg.MonAnId = ? AND dg.TrangThai = 1 " +
            "ORDER BY dg.ThoiGian DESC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, monAnId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── Trung bình sao theo từng món
    public double trungBinhSaoTheoMon(int monAnId) {
        String sql = "SELECT AVG(SoSao) FROM tbldanhgia WHERE MonAnId = ? AND TrangThai = 1";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, monAnId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    // ── Đếm số đánh giá theo từng món
    public int demTheoMon(int monAnId) {
        String sql = "SELECT COUNT(*) FROM tbldanhgia WHERE MonAnId = ? AND TrangThai = 1";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, monAnId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    // ── Thêm đánh giá mới (từ phía khách hàng)
    public boolean insert(DanhGia dg) {
        String sql = "INSERT INTO tbldanhgia (TaiKhoanId, MonAnId, DonHangId, SoSao, NoiDung, TrangThai) " +
                     "VALUES (?, ?, ?, ?, ?, 1)";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dg.getTaiKhoanId());
            ps.setInt(2, dg.getMonAnId());
            ps.setInt(3, dg.getDonHangId());
            ps.setInt(4, dg.getSoSao());
            ps.setString(5, dg.getNoiDung());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Admin trả lời đánh giá
    public boolean phanHoi(int danhGiaId, String phanHoi) {
        String sql = "UPDATE tbldanhgia SET PhanHoi = ? WHERE DanhGiaId = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phanHoi);
            ps.setInt(2, danhGiaId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Admin ẩn/hiện đánh giá
    public boolean doiTrangThai(int danhGiaId, int trangThai) {
        String sql = "UPDATE tbldanhgia SET TrangThai = ? WHERE DanhGiaId = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trangThai);
            ps.setInt(2, danhGiaId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Xoá đánh giá
    public boolean delete(int danhGiaId) {
        String sql = "DELETE FROM tbldanhgia WHERE DanhGiaId = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, danhGiaId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Thống kê toàn bộ
    public int demTong() {
        String sql = "SELECT COUNT(*) FROM tbldanhgia";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public int demChuaPhanHoi() {
        String sql = "SELECT COUNT(*) FROM tbldanhgia WHERE (PhanHoi IS NULL OR PhanHoi = '') AND TrangThai = 1";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public double trungBinhSao() {
        String sql = "SELECT AVG(SoSao) FROM tbldanhgia WHERE TrangThai = 1";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    // ── Top món được đánh giá cao
    public List<Map<String, Object>> getTopRatedMon(int limit) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT m.TenMon, ROUND(AVG(dg.SoSao), 1) AS DiemTB, COUNT(*) AS SoLuong " +
                     "FROM tbldanhgia dg " +
                     "JOIN tblMonAn m ON dg.MonAnId = m.MonAnId " +
                     "WHERE dg.TrangThai = 1 " +
                     "GROUP BY dg.MonAnId, m.TenMon " +
                     "HAVING COUNT(*) >= 1 " +
                     "ORDER BY DiemTB DESC, SoLuong DESC LIMIT ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("tenMon", rs.getString("TenMon"));
                m.put("diemTB", rs.getDouble("DiemTB"));
                list.add(m);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── Mapping ResultSet → DanhGia
    private DanhGia map(ResultSet rs) throws SQLException {
        DanhGia dg = new DanhGia();
        dg.setDanhGiaId(rs.getInt("DanhGiaId"));
        dg.setTaiKhoanId(rs.getInt("TaiKhoanId"));
        dg.setMonAnId(rs.getInt("MonAnId"));
        dg.setSoSao(rs.getInt("SoSao"));
        dg.setNoiDung(rs.getString("NoiDung"));
        dg.setPhanHoi(rs.getString("PhanHoi"));
        dg.setThoiGian(rs.getTimestamp("ThoiGian"));
        dg.setTrangThai(rs.getInt("TrangThai"));
        dg.setHoTen(rs.getString("hoTen"));
        dg.setEmail(rs.getString("email"));
        dg.setTenMon(rs.getString("TenMon"));
        dg.setHinhAnh(rs.getString("HinhAnh"));
        return dg;
    }
}
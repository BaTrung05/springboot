package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.KhieuNai;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class KhieuNaiDAO {

    public void insert(KhieuNai kn) {
        String sql = "INSERT INTO tblKhieuNai (MaDonHang,TenKhachHang,LoaiVanDe,MoTa,HinhAnh,TrangThai,ThoiGian) VALUES (?,?,?,?,?,'Chưa xử lý',NOW())";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kn.getMaDonHang()); ps.setString(2, kn.getTenKhachHang());
            ps.setString(3, kn.getLoaiVanDe()); ps.setString(4, kn.getMoTa());
            ps.setString(5, kn.getHinhAnh()); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public KhieuNai getByMaDonHang(String maDonHang) {
        String sql = "SELECT * FROM tblKhieuNai WHERE MaDonHang=? ORDER BY KhieuNaiId DESC LIMIT 1";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maDonHang);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public List<KhieuNai> getAll(String loaiVanDe, String trangThai, String tuNgay, String denNgay, String tuKhoa, int page, int pageSize) {
        List<KhieuNai> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM tblKhieuNai WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (loaiVanDe != null) { sql.append("AND LoaiVanDe=? "); params.add(loaiVanDe); }
        if (trangThai != null) { sql.append("AND TrangThai=? "); params.add(trangThai); }
        if (tuNgay != null && !tuNgay.isEmpty()) { sql.append("AND DATE(ThoiGian)>=? "); params.add(tuNgay); }
        if (denNgay != null && !denNgay.isEmpty()) { sql.append("AND DATE(ThoiGian)<=? "); params.add(denNgay); }
        if (tuKhoa != null) { sql.append("AND (TenKhachHang LIKE ? OR MaDonHang LIKE ?) "); params.add("%"+tuKhoa+"%"); params.add("%"+tuKhoa+"%"); }
        sql.append("ORDER BY KhieuNaiId DESC LIMIT ? OFFSET ?");
        params.add(pageSize); params.add((page-1)*pageSize);
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i=0; i<params.size(); i++) ps.setObject(i+1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public int countAll(String loaiVanDe, String trangThai, String tuNgay, String denNgay, String tuKhoa) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM tblKhieuNai WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (loaiVanDe != null) { sql.append("AND LoaiVanDe=? "); params.add(loaiVanDe); }
        if (trangThai != null) { sql.append("AND TrangThai=? "); params.add(trangThai); }
        if (tuNgay != null && !tuNgay.isEmpty()) { sql.append("AND DATE(ThoiGian)>=? "); params.add(tuNgay); }
        if (denNgay != null && !denNgay.isEmpty()) { sql.append("AND DATE(ThoiGian)<=? "); params.add(denNgay); }
        if (tuKhoa != null) { sql.append("AND (TenKhachHang LIKE ? OR MaDonHang LIKE ?) "); params.add("%"+tuKhoa+"%"); params.add("%"+tuKhoa+"%"); }
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i=0; i<params.size(); i++) ps.setObject(i+1, params.get(i));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public int countTatCa() {
        return countBy(null, null);
    }

    public int countByTrangThai(String trangThai) {
        return countBy("TrangThai", trangThai);
    }

    private int countBy(String col, String val) {
        String sql = col == null ? "SELECT COUNT(*) FROM tblKhieuNai" : "SELECT COUNT(*) FROM tblKhieuNai WHERE " + col + "=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (col != null) ps.setString(1, val);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public void updateTrangThai(int id, String trangThai) {
        String sql = "UPDATE tblKhieuNai SET TrangThai=? WHERE KhieuNaiId=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trangThai); ps.setInt(2, id); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void savePhanHoi(int id, String phanHoi) {
        String sql = "UPDATE tblKhieuNai SET PhanHoi=?, ThoiGianPhanHoi=NOW(), TrangThai='Đã giải quyết' WHERE KhieuNaiId=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, phanHoi); ps.setInt(2, id); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void savePhanHoiTuChoi(int id, String lyDo) {
        String sql = "UPDATE tblKhieuNai SET PhanHoi=?, ThoiGianPhanHoi=NOW(), TrangThai='Từ chối xử lý' WHERE KhieuNaiId=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, lyDo); ps.setInt(2, id); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<Map<String, Object>> getTopLoaiVanDe(int limit) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT LoaiVanDe, COUNT(*) AS soLuong FROM tblKhieuNai GROUP BY LoaiVanDe ORDER BY soLuong DESC LIMIT ?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("loaiVanDe", rs.getString("LoaiVanDe"));
                row.put("soLuong", rs.getInt("soLuong"));
                list.add(row);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    private KhieuNai map(ResultSet rs) throws SQLException {
        KhieuNai kn = new KhieuNai();
        kn.setKhieuNaiId(rs.getInt("KhieuNaiId"));
        kn.setMaDonHang(rs.getString("MaDonHang"));
        kn.setTenKhachHang(rs.getString("TenKhachHang"));
        kn.setLoaiVanDe(rs.getString("LoaiVanDe"));
        kn.setMoTa(rs.getString("MoTa"));
        kn.setHinhAnh(rs.getString("HinhAnh"));
        kn.setTrangThai(rs.getString("TrangThai"));
        kn.setThoiGian(rs.getTimestamp("ThoiGian"));
        kn.setPhanHoi(rs.getString("PhanHoi"));
        try { kn.setThoiGianPhanHoi(rs.getTimestamp("ThoiGianPhanHoi")); } catch (Exception ignored) {}
        return kn;
    }
}
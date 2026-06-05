package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.KhuyenMai;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class KhuyenMaiDAO {

    public List<KhuyenMai> getAll(String keyword, String loaiGiam, String trangThai) {
        List<KhuyenMai> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM tblKhuyenMai WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append("AND (TenChienDich LIKE ? OR MaCode LIKE ?) ");
            params.add("%" + keyword + "%"); params.add("%" + keyword + "%");
        }
        if (loaiGiam != null && !loaiGiam.isEmpty()) { sql.append("AND LoaiGiam=? "); params.add(loaiGiam); }
        if (trangThai != null && !trangThai.isEmpty()) {
            sql.append("AND TrangThai=? ");
            params.add(trangThai);
            if ("ACTIVE".equals(trangThai)) {
                sql.append("AND NOW() BETWEEN NgayBatDau AND NgayKetThuc ");
            }
        }
        sql.append("ORDER BY id DESC");
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i+1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public KhuyenMai getById(int id) {
        String sql = "SELECT * FROM tblKhuyenMai WHERE id=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public KhuyenMai getByMaCode(String maCode) {
        String sql = "SELECT * FROM tblKhuyenMai WHERE MaCode=? AND TrangThai='ACTIVE'";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maCode);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(KhuyenMai km) {
        String sql = "INSERT INTO tblKhuyenMai (TenChienDich,MaCode,MoTa,LoaiGiam,GiaTriGiam,GiamToiDa," +
                     "DonHangToiThieu,TongLuotDung,MoiUserMot,DoiTuong,NgayBatDau,NgayKetThuc,TrangThai) " +
                     "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, km.getTenChienDich()); ps.setString(2, km.getMaCode());
            ps.setString(3, km.getMoTa()); ps.setString(4, km.getLoaiGiam());
            ps.setBigDecimal(5, km.getGiaTriGiam()); ps.setBigDecimal(6, km.getGiamToiDa());
            ps.setBigDecimal(7, km.getDonHangToiThieu());
            if (km.getTongLuotDung() != null) ps.setInt(8, km.getTongLuotDung()); else ps.setNull(8, Types.INTEGER);
            ps.setBoolean(9, km.isMoiUserMot()); ps.setString(10, km.getDoiTuong());
            ps.setTimestamp(11, km.getNgayBatDau()); ps.setTimestamp(12, km.getNgayKetThuc());
            ps.setString(13, km.getTrangThai());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean update(KhuyenMai km) {
        String sql = "UPDATE tblKhuyenMai SET TenChienDich=?,MaCode=?,MoTa=?,LoaiGiam=?,GiaTriGiam=?," +
                     "GiamToiDa=?,DonHangToiThieu=?,TongLuotDung=?,MoiUserMot=?,DoiTuong=?," +
                     "NgayBatDau=?,NgayKetThuc=?,TrangThai=? WHERE id=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, km.getTenChienDich()); ps.setString(2, km.getMaCode());
            ps.setString(3, km.getMoTa()); ps.setString(4, km.getLoaiGiam());
            ps.setBigDecimal(5, km.getGiaTriGiam()); ps.setBigDecimal(6, km.getGiamToiDa());
            ps.setBigDecimal(7, km.getDonHangToiThieu());
            if (km.getTongLuotDung() != null) ps.setInt(8, km.getTongLuotDung()); else ps.setNull(8, Types.INTEGER);
            ps.setBoolean(9, km.isMoiUserMot()); ps.setString(10, km.getDoiTuong());
            ps.setTimestamp(11, km.getNgayBatDau()); ps.setTimestamp(12, km.getNgayKetThuc());
            ps.setString(13, km.getTrangThai()); ps.setInt(14, km.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tblKhuyenMai WHERE id=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public void doiTrangThai(int id, String trangThai) {
        String sql = "UPDATE tblKhuyenMai SET TrangThai=? WHERE id=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trangThai); ps.setInt(2, id); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void tangLuotDung(int id) {
        String sql = "UPDATE tblKhuyenMai SET SoLuotDaDung=SoLuotDaDung+1 WHERE id=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public int demDangChay() {
        String sql = "SELECT COUNT(*) FROM tblKhuyenMai WHERE TrangThai='ACTIVE' AND NOW() BETWEEN NgayBatDau AND NgayKetThuc";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public double tongTienDaGiam() {
        // placeholder — cần bảng log sử dụng mã
        return 0;
    }

    private KhuyenMai map(ResultSet rs) throws SQLException {
        KhuyenMai km = new KhuyenMai();
        km.setId(rs.getInt("id"));
        km.setTenChienDich(rs.getString("TenChienDich"));
        km.setMaCode(rs.getString("MaCode"));
        km.setMoTa(rs.getString("MoTa"));
        km.setLoaiGiam(rs.getString("LoaiGiam"));
        km.setGiaTriGiam(rs.getBigDecimal("GiaTriGiam"));
        km.setGiamToiDa(rs.getBigDecimal("GiamToiDa"));
        km.setDonHangToiThieu(rs.getBigDecimal("DonHangToiThieu"));
        int tld = rs.getInt("TongLuotDung");
        km.setTongLuotDung(rs.wasNull() ? null : tld);
        km.setSoLuotDaDung(rs.getInt("SoLuotDaDung"));
        km.setMoiUserMot(rs.getBoolean("MoiUserMot"));
        km.setDoiTuong(rs.getString("DoiTuong"));
        km.setNgayBatDau(rs.getTimestamp("NgayBatDau"));
        km.setNgayKetThuc(rs.getTimestamp("NgayKetThuc"));
        km.setTrangThai(rs.getString("TrangThai"));
        return km;
    }
}
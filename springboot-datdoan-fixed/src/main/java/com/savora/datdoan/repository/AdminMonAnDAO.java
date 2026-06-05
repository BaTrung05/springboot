package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.MonAn;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class AdminMonAnDAO {

    // Lấy tất cả món ăn (có JOIN tên loại)
    public List<MonAn> getAllMonAn() {
        List<MonAn> list = new ArrayList<>();
        String sql = "SELECT m.*, l.TenLoaiMon FROM tblMonAn m " +
                     "LEFT JOIN tblLoaiMon l ON m.LoaiMonId = l.LoaiMonId " +
                     "ORDER BY m.LoaiMonId, m.TenMon";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MonAn m = mapRow(rs);
                m.setTenLoaiMon(rs.getString("TenLoaiMon"));
                list.add(m);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Lấy 1 món theo ID
    public MonAn getById(int id) {
        String sql = "SELECT m.*, l.TenLoaiMon FROM tblMonAn m " +
                     "LEFT JOIN tblLoaiMon l ON m.LoaiMonId = l.LoaiMonId " +
                     "WHERE m.MonAnId = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                MonAn m = mapRow(rs);
                m.setTenLoaiMon(rs.getString("TenLoaiMon"));
                return m;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // Thêm món mới
    public boolean insert(MonAn m) {
        String sql = "INSERT INTO tblMonAn (TenMon, MoTa, DonGia, HinhAnh, IsActive, LoaiMonId) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getTenMon());
            ps.setString(2, m.getMoTa());
            ps.setDouble(3, m.getDonGia());
            ps.setString(4, m.getHinhAnh());
            ps.setBoolean(5, m.isActive());
            ps.setInt(6, m.getLoaiMonId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // Sửa món
    public boolean update(MonAn m) {
        String sql = "UPDATE tblMonAn SET TenMon=?, MoTa=?, DonGia=?, HinhAnh=?, IsActive=?, LoaiMonId=? " +
                     "WHERE MonAnId=?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getTenMon());
            ps.setString(2, m.getMoTa());
            ps.setDouble(3, m.getDonGia());
            ps.setString(4, m.getHinhAnh());
            ps.setBoolean(5, m.isActive());
            ps.setInt(6, m.getLoaiMonId());
            ps.setInt(7, m.getMonAnId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // Xóa món
    public boolean delete(int id) {
        String sql = "DELETE FROM tblMonAn WHERE MonAnId = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // Thống kê: đếm theo loại
    public Map<String, Integer> thongKeTheoLoai() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT l.TenLoaiMon, COUNT(m.MonAnId) as SoMon " +
                     "FROM tblLoaiMon l LEFT JOIN tblMonAn m ON l.LoaiMonId = m.LoaiMonId AND m.IsActive=1 " +
                     "GROUP BY l.LoaiMonId, l.TenLoaiMon ORDER BY l.LoaiMonId";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("TenLoaiMon"), rs.getInt("SoMon"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return map;
    }

    // Tổng số món
    public int tongSoMon() {
        String sql = "SELECT COUNT(*) FROM tblMonAn WHERE IsActive = 1";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    private MonAn mapRow(ResultSet rs) throws SQLException {
        MonAn m = new MonAn();
        m.setMonAnId(rs.getInt("MonAnId"));
        m.setTenMon(rs.getString("TenMon"));
        m.setMoTa(rs.getString("MoTa"));
        m.setDonGia(rs.getDouble("DonGia"));
        m.setHinhAnh(rs.getString("HinhAnh"));
        m.setActive(rs.getBoolean("IsActive"));
        m.setLoaiMonId(rs.getInt("LoaiMonId"));
        return m;
    }
}
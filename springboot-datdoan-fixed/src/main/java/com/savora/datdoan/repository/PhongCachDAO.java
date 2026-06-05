package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.PhongCach;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class PhongCachDAO {

    public List<PhongCach> getAll() {
        List<PhongCach> list = new ArrayList<>();
        String sql = "SELECT * FROM tblPhongCach ORDER BY ThuTu ASC, PhongCachId ASC";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(PhongCach pc) {
        // Tự sinh MaPhongCach từ tên (vd: "Châu Á" → "ChauA")
        if (pc.getMaPhongCach() == null || pc.getMaPhongCach().isEmpty()) {
            pc.setMaPhongCach(taoMa(pc.getTenPhongCach()));
        }
        String sql = "INSERT INTO tblPhongCach (MaPhongCach,TenPhongCach,Icon,ThuTu,TrangThai) VALUES (?,?,?,1,1)";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pc.getMaPhongCach()); ps.setString(2, pc.getTenPhongCach()); ps.setString(3, pc.getIcon());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean update(PhongCach pc) {
        String sql = "UPDATE tblPhongCach SET TenPhongCach=?,Icon=? WHERE PhongCachId=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pc.getTenPhongCach()); ps.setString(2, pc.getIcon()); ps.setInt(3, pc.getPhongCachId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tblPhongCach WHERE PhongCachId=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean doiTrangThai(int id, int trangThai) {
        String sql = "UPDATE tblPhongCach SET TrangThai=? WHERE PhongCachId=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, trangThai); ps.setInt(2, id); return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    private String taoMa(String ten) {
        if (ten == null) return "PC" + System.currentTimeMillis();
        return ten.replaceAll("\\s+", "").replaceAll("[^a-zA-Z0-9]", "");
    }

    private PhongCach map(ResultSet rs) throws SQLException {
        PhongCach pc = new PhongCach();
        pc.setPhongCachId(rs.getInt("PhongCachId"));
        pc.setMaPhongCach(rs.getString("MaPhongCach"));
        pc.setTenPhongCach(rs.getString("TenPhongCach"));
        pc.setIcon(rs.getString("Icon"));
        pc.setThuTu(rs.getInt("ThuTu"));
        pc.setTrangThai(rs.getInt("TrangThai"));
        return pc;
    }
}

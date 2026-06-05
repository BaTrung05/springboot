package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.ThucDon;
import com.savora.datdoan.entity.MonAn;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class ThucDonDAO {

    public ThucDon getOrCreateThucDon() {
        String sel = "SELECT * FROM tblThucDon LIMIT 1";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sel);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                ThucDon td = new ThucDon();
                td.setMaThucDon(rs.getInt("MaThucDon"));
                td.setTenThucDon(rs.getString("TenThucDon"));
                return td;
            }
        } catch (Exception e) { e.printStackTrace(); }
        // Tạo mới nếu chưa có
        String ins = "INSERT INTO tblThucDon (TenThucDon,TrangThai) VALUES ('Thực đơn chính',1)";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                ThucDon td = new ThucDon();
                td.setMaThucDon(rs.getInt(1));
                td.setTenThucDon("Thực đơn chính");
                return td;
            }
        } catch (Exception e) { e.printStackTrace(); }
        ThucDon td = new ThucDon(); td.setMaThucDon(1); return td;
    }

    public List<MonAn> getAllMonAnVoiTrangThai(int maThucDon, String phongCach) {
        List<MonAn> list = new ArrayList<>();
        String sql = "SELECT m.*, " +
                     "tdc.PhongCach IS NOT NULL AS daDang, " +
                     "tdc.PhongCach AS phongCachDaDang, " +
                     "(SELECT tdc2.PhongCach FROM tblThucDonChiTiet tdc2 " +
                     " WHERE tdc2.MonAnId=m.MonAnId AND tdc2.PhongCach != ? LIMIT 1) AS phongCachKhac " +
                     "FROM tblMonAn m " +
                     "LEFT JOIN tblThucDonChiTiet tdc ON tdc.MonAnId=m.MonAnId AND tdc.MaThucDon=? AND tdc.PhongCach=? " +
                     "WHERE m.IsActive=1 ORDER BY m.TenMon ASC";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, phongCach); ps.setInt(2, maThucDon); ps.setString(3, phongCach);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                MonAn m = new MonAn();
                m.setMonAnId(rs.getInt("MonAnId")); m.setTenMon(rs.getString("TenMon"));
                m.setDonGia(rs.getDouble("DonGia")); m.setHinhAnh(rs.getString("HinhAnh"));
                m.setActive(rs.getBoolean("IsActive")); m.setDaDang(rs.getBoolean("daDang"));
                // Nếu chưa đăng ở phong cách này thì check phong cách khác
                String pcDaDang = rs.getString("phongCachDaDang");
                if (pcDaDang == null) pcDaDang = rs.getString("phongCachKhac");
                m.setPhongCachDaDang(pcDaDang);
                list.add(m);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean dangMon(int maThucDon, int monAnId, String phongCach, String chuDe) {
    	String check = "SELECT MaThucDon FROM tblThucDonChiTiet WHERE MaThucDon=? AND MonAnId=? AND PhongCach=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(check)) {
            ps.setInt(1, maThucDon); ps.setInt(2, monAnId); ps.setString(3, phongCach);
            if (ps.executeQuery().next()) return false;
        } catch (Exception e) { e.printStackTrace(); return false; }
        String ins = "INSERT INTO tblThucDonChiTiet (MaThucDon,MonAnId,PhongCach,ChuDe,DaDang) VALUES (?,?,?,?,1)";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(ins)) {
            ps.setInt(1, maThucDon); ps.setInt(2, monAnId); ps.setString(3, phongCach); ps.setString(4, chuDe);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean goMon(int maThucDon, int monAnId, String phongCach) {
        String sql = "DELETE FROM tblThucDonChiTiet WHERE MaThucDon=? AND MonAnId=? AND PhongCach=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maThucDon); ps.setInt(2, monAnId); ps.setString(3, phongCach);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public Map<String, Integer> thongKeTheoPhongCach(int maThucDon) {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT PhongCach, COUNT(*) AS soMon FROM tblThucDonChiTiet WHERE MaThucDon=? GROUP BY PhongCach";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maThucDon);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) map.put(rs.getString("PhongCach"), rs.getInt("soMon"));
        } catch (Exception e) { e.printStackTrace(); }
        return map;
    }

    public List<MonAn> getMonAnDaDang(String phongCach, int danhMucId) {
        List<MonAn> list = new ArrayList<>();
        String sql = "SELECT m.* FROM tblMonAn m " +
                     "JOIN tblThucDonChiTiet tdc ON tdc.MonAnId=m.MonAnId " +
                     "JOIN tblThucDon td ON td.MaThucDon=tdc.MaThucDon " +
                     "WHERE tdc.PhongCach=? AND m.IsActive=1 AND m.LoaiMonId=? " +
                     "ORDER BY m.TenMon ASC";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, phongCach); ps.setInt(2, danhMucId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                MonAn m = new MonAn();
                m.setMonAnId(rs.getInt("MonAnId")); m.setTenMon(rs.getString("TenMon"));
                m.setDonGia(rs.getDouble("DonGia")); m.setHinhAnh(rs.getString("HinhAnh"));
                m.setActive(true); list.add(m);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}

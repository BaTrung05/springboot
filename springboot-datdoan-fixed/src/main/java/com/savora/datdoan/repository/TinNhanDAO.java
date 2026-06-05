package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.TinNhan;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class TinNhanDAO {

    public void insert(TinNhan tn) {
        String sql = "INSERT INTO tblTinNhan (NguoiGui,NguoiNhan,NoiDung,Loai,DaDoc) VALUES (?,?,?,?,0)";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tn.getNguoiGui()); ps.setString(2, tn.getNguoiNhan());
            ps.setString(3, tn.getNoiDung());
            ps.setString(4, tn.getLoai() != null ? tn.getLoai() : "TEXT");
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<TinNhan> getHoiThoai(String email) {
        List<TinNhan> list = new ArrayList<>();
        String sql = "SELECT * FROM tblTinNhan WHERE NguoiGui=? OR NguoiNhan=? ORDER BY ThoiGian ASC";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email); ps.setString(2, email);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public int demChuaDoc() {
        String sql = "SELECT COUNT(*) FROM tblTinNhan WHERE NguoiNhan='ADMIN' AND DaDoc=0";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public int demChuaDocCuaKhach(String email) {
        String sql = "SELECT COUNT(*) FROM tblTinNhan WHERE NguoiNhan=? AND DaDoc=0";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public void danhDauDaDoc(String email) {
        String sql = "UPDATE tblTinNhan SET DaDoc=1 WHERE NguoiGui=? AND NguoiNhan='ADMIN'";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void danhDauDaDocChoKhach(String email) {
        String sql = "UPDATE tblTinNhan SET DaDoc=1 WHERE NguoiGui='ADMIN' AND NguoiNhan=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<Map<String, Object>> getDanhSachKhach() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT conv.emailKhach, tk.hoTen, " +
                     "       last_t.NoiDung AS noiDungCuoi, last_t.ThoiGian AS thoiGianCuoi, " +
                     "       conv.soChuaDoc " +
                     "FROM (" +
                     "  SELECT " +
                     "    CASE WHEN NguoiGui='ADMIN' THEN NguoiNhan ELSE NguoiGui END AS emailKhach," +
                     "    MAX(ThoiGian) AS maxTime," +
                     "    SUM(CASE WHEN NguoiNhan='ADMIN' AND DaDoc=0 THEN 1 ELSE 0 END) AS soChuaDoc" +
                     "  FROM tblTinNhan" +
                     "  WHERE NguoiGui = 'ADMIN' OR NguoiNhan = 'ADMIN'" +
                     "  GROUP BY emailKhach" +
                     ") conv " +
                     "JOIN tblTinNhan last_t ON last_t.ThoiGian = conv.maxTime " +
                     "  AND (last_t.NguoiGui = conv.emailKhach OR last_t.NguoiNhan = conv.emailKhach) " +
                     "LEFT JOIN taikhoan tk ON tk.email = conv.emailKhach " +
                     "GROUP BY conv.emailKhach, tk.hoTen, last_t.NoiDung, last_t.ThoiGian, conv.soChuaDoc " +
                     "ORDER BY thoiGianCuoi DESC";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("emailKhach", rs.getString("emailKhach"));
                row.put("hoTen", rs.getString("hoTen"));
                row.put("noiDungCuoi", rs.getString("noiDungCuoi"));
                row.put("thoiGianCuoi", rs.getTimestamp("thoiGianCuoi"));
                row.put("soChuaDoc", rs.getInt("soChuaDoc"));
                list.add(row);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    private TinNhan map(ResultSet rs) throws SQLException {
        TinNhan t = new TinNhan();
        t.setId(rs.getInt("id"));
        t.setNguoiGui(rs.getString("NguoiGui"));
        t.setNguoiNhan(rs.getString("NguoiNhan"));
        t.setNoiDung(rs.getString("NoiDung"));
        t.setLoai(rs.getString("Loai"));
        t.setThoiGian(rs.getTimestamp("ThoiGian"));
        t.setDaDoc(rs.getBoolean("DaDoc"));
        return t;
    }
}
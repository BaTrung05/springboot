package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.TaiKhoan;
import com.savora.datdoan.entity.HangThanhVien;
import org.springframework.stereotype.Repository;
import java.sql.*;

@Repository
public class TaiKhoanDAO {

    // ── SỬA: bỏ matKhau khỏi WHERE, để Service check bcrypt ──
    public TaiKhoan dangNhap(String hoTen) {
        String sql = "SELECT t.*, " +
                     "COALESCE(SUM(CASE WHEN d.TrangThai=3 THEN d.TongTien ELSE 0 END),0) AS chiTieuTinh, " +
                     "h.HangId AS h_hangId, h.TenHang AS h_tenHang, h.Icon AS h_icon, " +
                     "h.MoTa AS h_moTa, h.DieuKienChi AS h_dieuKienChi, h.DieuKienDon AS h_dieuKienDon, " +
                     "h.QuyenLoi AS h_quyenLoi, h.LaMacDinh AS h_laMacDinh, " +
                     "h.TrangThai AS h_trangThai, h.ThuTu AS h_thuTu " +
                     "FROM taikhoan t " +
                     "LEFT JOIN tbldonhang d ON d.TaiKhoanId = t.id " +
                     "LEFT JOIN tblHangThanhVien h ON h.HangId = t.HangId " +
                     "WHERE t.hoTen=? AND t.vaiTro != 'banned' " +
                     "GROUP BY t.id";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hoTen);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public TaiKhoan getById(int id) {
        String sql = "SELECT t.*, COALESCE(SUM(CASE WHEN d.TrangThai=3 THEN d.TongTien ELSE 0 END),0) AS chiTieuTinh, " +
                     "h.HangId AS h_hangId, h.TenHang AS h_tenHang, h.Icon AS h_icon, " +
                     "h.MoTa AS h_moTa, h.DieuKienChi AS h_dieuKienChi, h.DieuKienDon AS h_dieuKienDon, " +
                     "h.QuyenLoi AS h_quyenLoi, h.LaMacDinh AS h_laMacDinh, " +
                     "h.TrangThai AS h_trangThai, h.ThuTu AS h_thuTu " +
                     "FROM taikhoan t " +
                     "LEFT JOIN tbldonhang d ON d.TaiKhoanId=t.id " +
                     "LEFT JOIN tblHangThanhVien h ON h.HangId = t.HangId " +
                     "WHERE t.id=? GROUP BY t.id";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public TaiKhoan findByHoTen(String hoTen) {
        String sql = "SELECT t.*, COALESCE(SUM(CASE WHEN d.TrangThai=3 THEN d.TongTien ELSE 0 END),0) AS chiTieuTinh, " +
                     "h.HangId AS h_hangId, h.TenHang AS h_tenHang, h.Icon AS h_icon, " +
                     "h.MoTa AS h_moTa, h.DieuKienChi AS h_dieuKienChi, h.DieuKienDon AS h_dieuKienDon, " +
                     "h.QuyenLoi AS h_quyenLoi, h.LaMacDinh AS h_laMacDinh, " +
                     "h.TrangThai AS h_trangThai, h.ThuTu AS h_thuTu " +
                     "FROM taikhoan t LEFT JOIN tbldonhang d ON d.TaiKhoanId=t.id " +
                     "LEFT JOIN tblHangThanhVien h ON h.HangId = t.HangId " +
                     "WHERE t.hoTen=? AND t.vaiTro != 'banned' GROUP BY t.id";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hoTen);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public TaiKhoan findByEmail(String email) {
        String sql = "SELECT t.*, COALESCE(SUM(CASE WHEN d.TrangThai=3 THEN d.TongTien ELSE 0 END),0) AS chiTieuTinh, " +
                     "h.HangId AS h_hangId, h.TenHang AS h_tenHang, h.Icon AS h_icon, " +
                     "h.MoTa AS h_moTa, h.DieuKienChi AS h_dieuKienChi, h.DieuKienDon AS h_dieuKienDon, " +
                     "h.QuyenLoi AS h_quyenLoi, h.LaMacDinh AS h_laMacDinh, " +
                     "h.TrangThai AS h_trangThai, h.ThuTu AS h_thuTu " +
                     "FROM taikhoan t LEFT JOIN tbldonhang d ON d.TaiKhoanId=t.id " +
                     "LEFT JOIN tblHangThanhVien h ON h.HangId = t.HangId " +
                     "WHERE t.email=? AND t.vaiTro != 'banned' GROUP BY t.id";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean dangKy(TaiKhoan tk) {
        String sql = "INSERT INTO taikhoan (hoTen,email,matKhau,soDienThoai,diaChi,vaiTro) VALUES (?,?,?,?,?,'user')";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tk.getHoTen()); ps.setString(2, tk.getEmail());
            ps.setString(3, tk.getMatKhau()); ps.setString(4, tk.getSoDienThoai());
            ps.setString(5, tk.getDiaChi());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean tenTonTai(String hoTen) {
        String sql = "SELECT id FROM taikhoan WHERE hoTen=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hoTen);
            return ps.executeQuery().next();
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean capNhatThongTin(int id, String hoTen, String sdt, String diaChi, String email, String ngaySinh, String anhDaiDien) {
        String sql = "UPDATE taikhoan SET hoTen=?, soDienThoai=?, diaChi=?, email=?, ngaySinh=? WHERE id=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hoTen); ps.setString(2, sdt);
            ps.setString(3, diaChi); ps.setString(4, email);
            ps.setString(5, ngaySinh != null && !ngaySinh.isEmpty() ? ngaySinh : null);
            ps.setInt(6, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public int resetMatKhau(String hoTen, String soDienThoai, String matKhauMoi) {
        String check = "SELECT id FROM taikhoan WHERE hoTen=? AND soDienThoai=?";
        int id = -1;
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(check)) {
            ps.setString(1, hoTen); ps.setString(2, soDienThoai);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return -1;
            id = rs.getInt("id");
        } catch (Exception e) { e.printStackTrace(); return 2; }
        String upd = "UPDATE taikhoan SET matKhau=? WHERE id=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(upd)) {
            ps.setString(1, matKhauMoi); ps.setInt(2, id);
            return ps.executeUpdate() > 0 ? 1 : 2;
        } catch (Exception e) { e.printStackTrace(); return 2; }
    }

    // ── SỬA: doiMatKhau không check plain text nữa, Service sẽ check bcrypt ──
    public TaiKhoan getForPasswordCheck(int id) {
        String sql = "SELECT * FROM taikhoan WHERE id=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                TaiKhoan tk = new TaiKhoan();
                tk.setTaiKhoanId(rs.getInt("id"));
                tk.setMatKhau(rs.getString("matKhau"));
                return tk;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public int updateMatKhau(int id, String matKhauMoiEncoded) {
        String upd = "UPDATE taikhoan SET matKhau=? WHERE id=?";
        try (Connection c = new DBContext().getConnection();
             PreparedStatement ps = c.prepareStatement(upd)) {
            ps.setString(1, matKhauMoiEncoded); ps.setInt(2, id);
            return ps.executeUpdate() > 0 ? 1 : 2;
        } catch (Exception e) { e.printStackTrace(); return 2; }
    }

    private TaiKhoan map(ResultSet rs) throws SQLException {
        TaiKhoan tk = new TaiKhoan();
        tk.setTaiKhoanId(rs.getInt("id"));
        tk.setHoTen(rs.getString("hoTen"));
        tk.setEmail(rs.getString("email"));
        tk.setMatKhau(rs.getString("matKhau"));
        tk.setSoDienThoai(rs.getString("soDienThoai"));
        tk.setDiaChi(rs.getString("diaChi"));
        tk.setVaiTro(rs.getString("vaiTro"));
        try { tk.setTongChiTieu(rs.getDouble("chiTieuTinh")); } catch (Exception e) { tk.setTongChiTieu(0); }

        try {
            int hangId = rs.getInt("h_hangId");
            if (!rs.wasNull() && hangId > 0) {
                HangThanhVien h = new HangThanhVien();
                h.setHangId(hangId);
                h.setTenHang(rs.getString("h_tenHang"));
                h.setIcon(rs.getString("h_icon"));
                h.setMoTa(rs.getString("h_moTa"));
                h.setDieuKienChi(rs.getDouble("h_dieuKienChi"));
                h.setDieuKienDon(rs.getInt("h_dieuKienDon"));
                h.setQuyenLoi(rs.getString("h_quyenLoi"));
                h.setLaMacDinh(rs.getBoolean("h_laMacDinh"));
                h.setTrangThai(rs.getString("h_trangThai"));
                h.setThuTu(rs.getInt("h_thuTu"));
                tk.setHangThanhVienObj(h);
            }
        } catch (Exception ignored) {}

        return tk;
    }
}
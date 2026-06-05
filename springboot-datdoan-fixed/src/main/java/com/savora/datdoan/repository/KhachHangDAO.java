package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.TaiKhoan;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class KhachHangDAO {

    // Các vai trò được coi là "khách hàng" — thêm vào đây nếu DB dùng tên khác
    private static final String VAI_TRO_FILTER = "t.vaiTro IN ('user', 'customer')";

    /**
     * Lấy danh sách tất cả khách hàng kèm thống kê đơn hàng.
     * @param keyword  tìm theo tên / email / sđt (null = không lọc)
     * @param hang     lọc hạng thành viên: dong|bac|vang|kimcuong (null = tất cả)
     * @param trangThai lọc trạng thái: active|locked (null = tất cả)
     */
    public List<KhachHangDTO> getDanhSach(String keyword, String hang, String trangThai) {
        StringBuilder sql = new StringBuilder(
            "SELECT t.id, t.hoTen, t.email, t.soDienThoai, t.diaChi, " +
            "       t.ngaySinh, t.trangThai, t.ngayTao, " +
            "       COALESCE(stats.tongDon,       0) AS tongDon, " +
            "       COALESCE(stats.hoanThanh,     0) AS hoanThanh, " +
            "       COALESCE(stats.daHuy,         0) AS daHuy, " +
            "       COALESCE(stats.tongChiTieu,   0) AS tongChiTieu, " +
            "       COALESCE(stats.donGanNhat, NULL) AS donGanNhat " +
            "FROM taikhoan t " +
            "LEFT JOIN ( " +
            "    SELECT TaiKhoanId, " +
            "           COUNT(*) AS tongDon, " +
            "           SUM(CASE WHEN TrangThai = 3 THEN 1 ELSE 0 END) AS hoanThanh, " +
            "           SUM(CASE WHEN TrangThai = 4 THEN 1 ELSE 0 END) AS daHuy, " +
            "           SUM(CASE WHEN TrangThai = 3 THEN TongTien ELSE 0 END) AS tongChiTieu, " +
            "           MAX(NgayDat) AS donGanNhat " +
            "    FROM tblDonHang GROUP BY TaiKhoanId " +
            ") stats ON stats.TaiKhoanId = t.id " +
            "WHERE " + VAI_TRO_FILTER + " "
        );

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (t.hoTen LIKE ? OR t.email LIKE ? OR t.soDienThoai LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw); params.add(kw); params.add(kw);
        }
        if (hang != null && !hang.isEmpty()) {
            // Tính hạng theo tongChiTieu trực tiếp trong SQL
            switch (hang) {
                case "dong":     sql.append("AND COALESCE(stats.tongChiTieu,0) < 500000 "); break;
                case "bac":      sql.append("AND COALESCE(stats.tongChiTieu,0) >= 500000  AND COALESCE(stats.tongChiTieu,0) < 1500000 "); break;
                case "vang":     sql.append("AND COALESCE(stats.tongChiTieu,0) >= 1500000 AND COALESCE(stats.tongChiTieu,0) < 5000000 "); break;
                case "kimcuong": sql.append("AND COALESCE(stats.tongChiTieu,0) >= 5000000 "); break;
            }
        }
        if (trangThai != null && !trangThai.isEmpty()) {
            sql.append("AND t.trangThai = ? ");
            params.add(trangThai);
        }
        sql.append("ORDER BY t.ngayTao DESC");

        List<KhachHangDTO> list = new ArrayList<>();
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++)
                ps.setObject(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }


    /**
     * Đếm số khách hàng theo hạng thành viên (dựa trên tổng chi tiêu đơn hoàn thành).
     * dong < 500k | bac 500k-1.5M | vang 1.5M-5M | kimcuong >= 5M
     */
    public int countByHang(String hang) {
        String condition;
        switch (hang) {
            case "dong":     condition = "< 500000";                           break;
            case "bac":      condition = ">= 500000  AND s < 1500000";        break;
            case "vang":     condition = ">= 1500000 AND s < 5000000";        break;
            case "kimcuong": condition = ">= 5000000";                        break;
            default: return 0;
        }
        // Dùng subquery tính tổng chi tiêu mỗi user rồi đếm
        String sql = "SELECT COUNT(*) FROM ("
                   + "  SELECT TaiKhoanId, SUM(TongTien) AS s FROM tblDonHang "
                   + "  WHERE TrangThai = 3 GROUP BY TaiKhoanId"
                   + ") sub WHERE s " + condition;
        // Với hạng đồng cần tính cả user chưa có đơn nào
        if ("dong".equals(hang)) {
            sql = "SELECT COUNT(*) FROM taikhoan t WHERE vaiTro IN ('user','customer') AND "
                + "COALESCE((SELECT SUM(TongTien) FROM tblDonHang WHERE TaiKhoanId=t.id AND TrangThai=3),0) < 500000";
        }
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /** Đếm tổng khách hàng */
    public int demTong() {
        String sql = "SELECT COUNT(*) FROM taikhoan WHERE vaiTro IN ('user','customer')";
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /** Đếm khách mới trong tháng */
    public int demKhachMoiThang() {
        String sql = "SELECT COUNT(*) FROM taikhoan " +
                     "WHERE vaiTro IN ('user','customer') AND MONTH(ngayTao)=MONTH(NOW()) AND YEAR(ngayTao)=YEAR(NOW())";
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /** Đếm khách VIP (kim cương) */
    public int demKhachVip() {
        String sql = "SELECT COUNT(DISTINCT TaiKhoanId) FROM tblDonHang " +
                     "WHERE TrangThai=3 GROUP BY TaiKhoanId HAVING SUM(TongTien) >= 5000000";
        // Cách đơn giản hơn: đếm số kết quả trả về
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT COUNT(*) FROM (" + sql + ") x");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /** Khóa / mở khóa tài khoản */
    public boolean doiTrangThai(int id, String trangThai) {
        String sql = "UPDATE taikhoan SET trangThai=? WHERE id=? AND vaiTro IN ('user','customer')";
        try (Connection con = new DBContext().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── DTO nội bộ ─────────────────────────────────────────────────────────
    private KhachHangDTO mapRow(ResultSet rs) throws SQLException {
        KhachHangDTO d = new KhachHangDTO();
        d.setId(rs.getInt("id"));
        d.setHoTen(rs.getString("hoTen"));
        d.setEmail(rs.getString("email"));
        d.setSoDienThoai(rs.getString("soDienThoai"));
        d.setDiaChi(rs.getString("diaChi"));
        d.setTrangThai(rs.getString("trangThai"));
        d.setTongDon(rs.getInt("tongDon"));
        d.setHoanThanh(rs.getInt("hoanThanh"));
        d.setDaHuy(rs.getInt("daHuy"));
        d.setTongChiTieu(rs.getDouble("tongChiTieu"));
        // Tính hạng
        d.setHangThanhVien(com.savora.datdoan.entity.TaiKhoan.tinhHang(d.getTongChiTieu()));
        // Điểm tích lũy (1 điểm / 1000đ)
        d.setDiemTichLuy((int)(d.getTongChiTieu() / 1000));
        try {
            Date ns = rs.getDate("ngaySinh");
            if (ns != null) d.setNgaySinh(ns.toString());
            Timestamp donGN = rs.getTimestamp("donGanNhat");
            if (donGN != null) d.setDonGanNhat(new java.text.SimpleDateFormat("dd/MM/yyyy").format(donGN));
            Timestamp ngayTao = rs.getTimestamp("ngayTao");
            if (ngayTao != null) d.setNgayTao(new java.text.SimpleDateFormat("dd/MM/yyyy").format(ngayTao));
        } catch (Exception ignored) {}
        return d;
    }

    // ── Inner DTO ──────────────────────────────────────────────────────────
    public static class KhachHangDTO {
        private int id;
        private String hoTen, email, soDienThoai, diaChi;
        private String trangThai = "active";
        private String hangThanhVien;
        private String ngaySinh, donGanNhat, ngayTao;
        private int tongDon, hoanThanh, daHuy, diemTichLuy;
        private double tongChiTieu;

        // Getters and Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public String getHoTen() { return hoTen; }
        public void setHoTen(String hoTen) { this.hoTen = hoTen; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getSoDienThoai() { return soDienThoai; }
        public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

        public String getDiaChi() { return diaChi; }
        public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

        public String getTrangThai() { return trangThai; }
        public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

        public String getHangThanhVien() { return hangThanhVien; }
        public void setHangThanhVien(String hangThanhVien) { this.hangThanhVien = hangThanhVien; }

        public String getNgaySinh() { return ngaySinh; }
        public void setNgaySinh(String ngaySinh) { this.ngaySinh = ngaySinh; }

        public String getDonGanNhat() { return donGanNhat; }
        public void setDonGanNhat(String donGanNhat) { this.donGanNhat = donGanNhat; }

        public String getNgayTao() { return ngayTao; }
        public void setNgayTao(String ngayTao) { this.ngayTao = ngayTao; }

        public int getTongDon() { return tongDon; }
        public void setTongDon(int tongDon) { this.tongDon = tongDon; }

        public int getHoanThanh() { return hoanThanh; }
        public void setHoanThanh(int hoanThanh) { this.hoanThanh = hoanThanh; }

        public int getDaHuy() { return daHuy; }
        public void setDaHuy(int daHuy) { this.daHuy = daHuy; }

        public int getDiemTichLuy() { return diemTichLuy; }
        public void setDiemTichLuy(int diemTichLuy) { this.diemTichLuy = diemTichLuy; }

        public double getTongChiTieu() { return tongChiTieu; }
        public void setTongChiTieu(double tongChiTieu) { this.tongChiTieu = tongChiTieu; }
    }
}
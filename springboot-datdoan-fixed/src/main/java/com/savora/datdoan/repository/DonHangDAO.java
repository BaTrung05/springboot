package com.savora.datdoan.repository;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.entity.DonHang;
import com.savora.datdoan.entity.DonHangChiTiet;
import com.savora.datdoan.entity.CartItem;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class DonHangDAO {

    // ── 1. Tạo đơn hàng mới (TrangThai mặc định = 0) ──────────────
    public int insertDonHang(String tenKhach, String sdt, String diaChi,
            String hinhThuc, String ghiChu, double tongTien, int taiKhoanId) {

        int id = 0;
        try {
            Connection conn = new DBContext().getConnection();
            String sql = "INSERT INTO tblDonHang (TenKhach, SoDienThoai, DiaChi, HinhThuc, GhiChu, TongTien, TrangThai, NgayDat, NgayCapNhat, TaiKhoanId) "
                       + "VALUES (?, ?, ?, ?, ?, ?, 0, NOW(), NOW(), ?)";

            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, tenKhach);
            ps.setString(2, sdt);
            ps.setString(3, diaChi);
            ps.setString(4, hinhThuc);
            ps.setString(5, ghiChu);
            ps.setDouble(6, tongTien);
            ps.setInt(7, taiKhoanId);

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                id = rs.getInt(1);
            }

            System.out.println(">>> INSERT DONHANG ID: " + id);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return id;
    }

    // ── 2. Lấy tất cả đơn (dùng cho Admin) ────────────────────────
    public List<DonHang> getAllDonHang() {
        List<DonHang> list = new ArrayList<>();
        String sql = "SELECT * FROM tblDonHang ORDER BY DonHangId DESC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── 3. Lấy đơn hàng theo SĐT (dùng cho trang orders của khách) ─
    public List<DonHang> getDonHangBySdt(String sdt) {
        List<DonHang> list = new ArrayList<>();
        String sql = "SELECT * FROM tblDonHang WHERE SoDienThoai = ? ORDER BY DonHangId DESC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sdt);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { DonHang dh = mapRow(rs); fillChiTiet(dh); list.add(dh); }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── 4. Lấy đơn theo trạng thái (dùng cho Admin lọc tab) ────────
    public List<DonHang> getDonHangByTrangThai(int trangThai) {
        List<DonHang> list = new ArrayList<>();
        String sql = "SELECT * FROM tblDonHang WHERE TrangThai = ? ORDER BY DonHangId DESC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trangThai);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── 5. Cập nhật trạng thái đơn + NgayCapNhat (Admin) ───────────
    public boolean updateTrangThai(int donHangId, int trangThai) {
        String sql = "UPDATE tblDonHang SET TrangThai = ?, NgayCapNhat = NOW() " +
                     "WHERE DonHangId = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trangThai);
            ps.setInt(2, donHangId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // ── 6. Lấy đơn cho tab "Đơn hàng" (Active + Gần đây) ─────────────
    public List<DonHang> getDonHangHienThi(String sdt) {
        List<DonHang> list = new ArrayList<>();
        String sql = "SELECT * FROM tblDonHang " +
                     "WHERE SoDienThoai = ? " +
                     "AND (" +
                     "  TrangThai NOT IN (3, 4) " +
                     "  OR (TrangThai IN (3, 4) " +
                     "      AND NgayCapNhat >= DATE_SUB(NOW(), INTERVAL 10 DAY))" +
                     ") " +
                     "ORDER BY DonHangId DESC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sdt);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { DonHang dh = mapRow(rs); fillChiTiet(dh); list.add(dh); }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── 7. Lấy lịch sử đơn hàng (Hoàn thành + Đã hủy) ───────────────
    public List<DonHang> getLichSuDonHang(String sdt) {
        List<DonHang> list = new ArrayList<>();
        String sql = "SELECT * FROM tblDonHang " +
                     "WHERE SoDienThoai = ? " +
                     "AND TrangThai IN (3, 4) " +
                     "ORDER BY NgayCapNhat DESC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sdt);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { DonHang dh = mapRow(rs); fillChiTiet(dh); list.add(dh); }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── Helper: map ResultSet → DonHang ────────────────────────────
    private DonHang mapRow(ResultSet rs) throws SQLException {
        DonHang dh = new DonHang();
        dh.setDonHangId(rs.getInt("DonHangId"));
        dh.setTenKhach(rs.getString("TenKhach"));
        dh.setSdt(rs.getString("SoDienThoai"));
        dh.setDiaChi(rs.getString("DiaChi"));
        dh.setHinhThuc(rs.getString("HinhThuc"));
        dh.setGhiChu(rs.getString("GhiChu"));
        dh.setTongTien(rs.getDouble("TongTien"));
        dh.setTrangThai(rs.getInt("TrangThai"));
        dh.setTaiKhoanId(rs.getInt("TaiKhoanId"));
        dh.setNgayCapNhat(rs.getTimestamp("NgayCapNhat"));
        return dh;
    }


    // ── Load chi tiết món vào đơn hàng ──────────────────────────────
    private void fillChiTiet(DonHang dh) {
        try {
            dh.setChiTietDonHang(getChiTietByDonHangId(dh.getDonHangId()));
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ── Các phương thức hỗ trợ khác ──────────────────────────────────
    public void insertChiTiet(int donHangId, List<CartItem> cart) {
        try {
            Connection conn = new DBContext().getConnection();
            String sql = "INSERT INTO tblDonHangChiTiet (DonHangId, MonAnId, SoLuong, DonGia) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            for (CartItem item : cart) {
                ps.setInt(1, donHangId);
                ps.setInt(2, item.getMonAn().getMonAnId());
                ps.setInt(3, item.getSoLuong());
                ps.setDouble(4, item.getMonAn().getDonGia());
                ps.executeUpdate();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public DonHang getById(int donHangId) {
        String sql = "SELECT * FROM tblDonHang WHERE DonHangId = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donHangId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean updateThongTin(int donHangId, String tenKhach, String diaChi, String ghiChu, String hinhThuc) {
        String sql = "UPDATE tblDonHang SET TenKhach=?, DiaChi=?, GhiChu=?, HinhThuc=?, NgayCapNhat=NOW() " +
                     "WHERE DonHangId=? AND TrangThai=0";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenKhach);
            ps.setString(2, diaChi);
            ps.setString(3, ghiChu);
            ps.setString(4, hinhThuc);
            ps.setInt(5, donHangId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    public List<DonHang> getDonHangHienThiTheoUser(int taiKhoanId) {
        List<DonHang> list = new ArrayList<>();
        String sql = "SELECT * FROM tblDonHang " +
                     "WHERE TaiKhoanId = ? " +
                     "AND (" +
                     "  TrangThai NOT IN (3, 4) " +
                     "  OR (TrangThai IN (3, 4) " +
                     "      AND NgayCapNhat >= DATE_SUB(NOW(), INTERVAL 10 DAY))" +
                     ") " +
                     "ORDER BY DonHangId DESC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, taiKhoanId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { DonHang dh = mapRow(rs); fillChiTiet(dh); list.add(dh); }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<DonHang> getLichSuDonHangTheoUser(int taiKhoanId) {
        List<DonHang> list = new ArrayList<>();
        String sql = "SELECT * FROM tblDonHang " +
                     "WHERE TaiKhoanId = ? " +
                     "AND TrangThai IN (3, 4) " +
                     "ORDER BY NgayCapNhat DESC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, taiKhoanId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { DonHang dh = mapRow(rs); fillChiTiet(dh); list.add(dh); }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<DonHangChiTiet> getChiTietByDonHangId(int donHangId) {
        List<DonHangChiTiet> list = new ArrayList<>();
        String sql = "SELECT ct.Id AS ChiTietId, ct.DonHangId, ct.MonAnId, ct.SoLuong, ct.DonGia, "
                   + "       m.TenMon, m.HinhAnh, "
                   + "       (SELECT dg.PhanHoi FROM tbldanhgia dg "
                   + "         WHERE dg.MonAnId   = ct.MonAnId "
                   + "           AND dg.DonHangId = ct.DonHangId "
                   + "         ORDER BY dg.ThoiGian DESC LIMIT 1) AS PhanHoi, "
                   + "       EXISTS (SELECT 1 FROM tbldanhgia dg2 "
                   + "               WHERE dg2.MonAnId   = ct.MonAnId "
                   + "                 AND dg2.DonHangId = ct.DonHangId) AS DaDanhGia "
                   + "FROM tblDonHangChiTiet ct "
                   + "JOIN tblMonAn m ON ct.MonAnId = m.MonAnId "
                   + "WHERE ct.DonHangId = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donHangId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DonHangChiTiet ct = new DonHangChiTiet();
                ct.setChiTietId(rs.getInt("ChiTietId"));
                ct.setDonHangId(rs.getInt("DonHangId"));
                ct.setMonAnId(rs.getInt("MonAnId"));
                ct.setSoLuong(rs.getInt("SoLuong"));
                ct.setDonGia(rs.getDouble("DonGia"));
                ct.setTenMon(rs.getString("TenMon"));
                ct.setHinhAnh(rs.getString("HinhAnh"));
                ct.setPhanHoi(rs.getString("PhanHoi"));
                ct.setDaDanhGia(rs.getBoolean("DaDanhGia"));
                list.add(ct);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ══════════════════════════════════════════
    //  THỐNG KÊ DASHBOARD — ĐÃ ĐƯỢC FIX LỖI 500
    // ══════════════════════════════════════════

    /** Doanh thu hôm nay (chỉ tính đơn TrangThai = 3 - Hoàn thành) */
    public double getDoanhThuHomNay() {
        String sql = "SELECT COALESCE(SUM(TongTien), 0) FROM tblDonHang " +
                     "WHERE TrangThai = 3 AND DATE(NgayCapNhat) = CURDATE()";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /** Doanh thu hôm qua (để tính % tăng/giảm) */
    public double getDoanhThuHomQua() {
        String sql = "SELECT COALESCE(SUM(TongTien), 0) FROM tblDonHang " +
                     "WHERE TrangThai = 3 AND DATE(NgayCapNhat) = DATE_SUB(CURDATE(), INTERVAL 1 DAY)";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /** Doanh thu tháng này */
    public double getDoanhThuThangNay() {
        String sql = "SELECT COALESCE(SUM(TongTien), 0) FROM tblDonHang " +
                     "WHERE TrangThai = 3 " +
                     "AND MONTH(NgayCapNhat) = MONTH(CURDATE()) " +
                     "AND YEAR(NgayCapNhat)  = YEAR(CURDATE())";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /** Doanh thu tháng trước */
    public double getDoanhThuThangTruoc() {
        String sql = "SELECT COALESCE(SUM(TongTien), 0) FROM tblDonHang " +
                     "WHERE TrangThai = 3 " +
                     "AND MONTH(NgayCapNhat) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)) " +
                     "AND YEAR(NgayCapNhat)  = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /** Doanh thu năm nay */
    public double getDoanhThuNamNay() {
        String sql = "SELECT COALESCE(SUM(TongTien), 0) FROM tblDonHang " +
                     "WHERE TrangThai = 3 AND YEAR(NgayCapNhat) = YEAR(CURDATE())";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /** Tổng số đơn hàng */
    public int getTongDonHang() {
        String sql = "SELECT COUNT(*) FROM tblDonHang";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /** Số đơn hôm nay */
    public int getDonHomNay() {
        String sql = "SELECT COUNT(*) FROM tblDonHang WHERE DATE(NgayCapNhat) = CURDATE()";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /** Đếm đơn theo từng trạng thái: 0=Chờ, 1=Chế biến, 2=Giao, 3=Hoàn thành, 4=Hủy */
    public Map<Integer, Integer> thongKeTrangThaiDon() {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i <= 4; i++) map.put(i, 0);
        String sql = "SELECT TrangThai, COUNT(*) AS SoLuong FROM tblDonHang GROUP BY TrangThai";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getInt("TrangThai"), rs.getInt("SoLuong"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return map;
    }

    /**
     * Doanh thu theo khoang thoi gian tu chon (yyyy-MM-dd)
     * Tu dong nhom theo ngay neu <= 31 ngay, nhom theo thang neu > 31 ngay
     */
    public Map<String, Double> getDoanhThuTheoKhoang(String from, String to) {
        Map<String, Double> map = new LinkedHashMap<>();
        try {
            java.time.LocalDate dFrom = java.time.LocalDate.parse(from);
            java.time.LocalDate dTo   = java.time.LocalDate.parse(to);
            long soNgay = java.time.temporal.ChronoUnit.DAYS.between(dFrom, dTo) + 1;

            String groupFormat, labelFormat;
            if (soNgay <= 31) {
                groupFormat = "DATE(NgayCapNhat)";
                labelFormat = "%d/%m";
                java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM");
                for (java.time.LocalDate d = dFrom; !d.isAfter(dTo); d = d.plusDays(1)) {
                    map.put(d.format(fmt), 0.0);
                }
            } else {
                groupFormat = "DATE_FORMAT(NgayCapNhat, '%Y-%m')";
                labelFormat = "%m/%Y";
                java.time.YearMonth ymFrom = java.time.YearMonth.from(dFrom);
                java.time.YearMonth ymTo   = java.time.YearMonth.from(dTo);
                java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("MM/yyyy");
                for (java.time.YearMonth ym = ymFrom; !ym.isAfter(ymTo); ym = ym.plusMonths(1)) {
                    map.put(ym.format(fmt), 0.0);
                }
            }

            String sql = "SELECT DATE_FORMAT(NgayCapNhat, '" + labelFormat + "') AS Nhan, " +
                         "       COALESCE(SUM(TongTien), 0) AS DoanhThu " +
                         "FROM tblDonHang " +
                         "WHERE TrangThai = 3 " +
                         "AND DATE(NgayCapNhat) BETWEEN ? AND ? " +
                         "GROUP BY " + groupFormat +
                         " ORDER BY " + groupFormat + " ASC";
            try (Connection conn = new DBContext().getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, from);
                ps.setString(2, to);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    map.put(rs.getString("Nhan"), rs.getDouble("DoanhThu"));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return map;
    }

    /**
     * Doanh thu 7 ngày gần nhất
     * Trả về Map<"dd/MM", doanh_thu>
     */
    public Map<String, Double> getDoanhThu7Ngay() {
        Map<String, Double> map = new LinkedHashMap<>();
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter dtFmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM");
        for (int i = 6; i >= 0; i--) {
            map.put(today.minusDays(i).format(dtFmt), 0.0);
        }
        String sql = "SELECT DATE_FORMAT(NgayCapNhat, '%d/%m') AS Ngay, " +
                     "       COALESCE(SUM(TongTien), 0) AS DoanhThu " +
                     "FROM tblDonHang " +
                     "WHERE TrangThai = 3 " +
                     "AND DATE(NgayCapNhat) >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
                     "GROUP BY DATE(NgayCapNhat), Ngay " +
                     "ORDER BY DATE(NgayCapNhat) ASC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("Ngay"), rs.getDouble("DoanhThu"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return map;
    }

    /**
     * Doanh thu 12 tháng trong năm hiện tại
     * Trả về Map<"Tháng N", doanh_thu>
     */
    public Map<String, Double> getDoanhThu12Thang() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) map.put("T" + i, 0.0);
        String sql = "SELECT MONTH(NgayCapNhat) AS Thang, " +
                     "       COALESCE(SUM(TongTien), 0) AS DoanhThu " +
                     "FROM tblDonHang " +
                     "WHERE TrangThai = 3 AND YEAR(NgayCapNhat) = YEAR(CURDATE()) " +
                     "GROUP BY MONTH(NgayCapNhat) ORDER BY Thang ASC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put("T" + rs.getInt("Thang"), rs.getDouble("DoanhThu"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return map;
    }

    /**
     * Số đơn theo khung giờ (0-23)
     * Trả về int[24]
     */
    public int[] getThongKeTheoGio() {
        int[] arr = new int[24];
        String sql = "SELECT HOUR(NgayCapNhat) AS Gio, COUNT(*) AS SoLuong " +
                     "FROM tblDonHang " +
                     "WHERE TrangThai = 3 " +
                     "GROUP BY HOUR(NgayCapNhat)";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int gio = rs.getInt("Gio");
                if (gio >= 0 && gio < 24) arr[gio] = rs.getInt("SoLuong");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return arr;
    }

    /**
     * Top 5 món bán chạy
     * Trả về List<Map> với keys: tenMon, soLuong, phanTram
     */
    public List<Map<String, Object>> getTopMonBanChay(int limit) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT m.TenMon, SUM(ct.SoLuong) AS TongBan " +
                     "FROM tblDonHangChiTiet ct " +
                     "JOIN tblMonAn m ON ct.MonAnId = m.MonAnId " +
                     "JOIN tblDonHang dh ON ct.DonHangId = dh.DonHangId " +
                     "WHERE dh.TrangThai = 3 " +
                     "GROUP BY m.MonAnId, m.TenMon " +
                     "ORDER BY TongBan DESC LIMIT ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            int maxSoLuong = -1;
            List<Object[]> temp = new ArrayList<>();
            while (rs.next()) {
                int sl = rs.getInt("TongBan");
                if (maxSoLuong < 0) maxSoLuong = sl;
                temp.add(new Object[]{ rs.getString("TenMon"), sl });
            }
            for (Object[] row : temp) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("tenMon", row[0]);
                m.put("soLuong", row[1]);
                m.put("phanTram", maxSoLuong > 0 ? Math.round(((int)row[1]) * 100.0 / maxSoLuong) : 0);
                list.add(m);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Tổng số khách hàng có đơn (user)
     */
    public int getTongKhachHang() {
        String sql = "SELECT COUNT(DISTINCT TaiKhoanId) FROM tblDonHang WHERE TaiKhoanId > 0";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /**
     * Số khách mới trong tuần này
     */
    public int getKhachMoiTuanNay() {
        String sql = "SELECT COUNT(DISTINCT TaiKhoanId) FROM tblDonHang " +
                     "WHERE TaiKhoanId > 0 AND NgayCapNhat >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    /**
     * Top 5 khách VIP (nhiều đơn hoàn thành nhất)
     * Trả về List<Map> với keys: hoTen, soDon, tongTien, initials
     */
    public List<Map<String, Object>> getTopKhachVip(int limit) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT tk.hoTen, COUNT(dh.DonHangId) AS SoDon, " +
                     "       COALESCE(SUM(dh.TongTien), 0) AS TongTien " +
                     "FROM tblDonHang dh " +
                     "JOIN taikhoan tk ON dh.TaiKhoanId = tk.id " +
                     "WHERE dh.TrangThai = 3 " +
                     "GROUP BY dh.TaiKhoanId, tk.hoTen " +
                     "ORDER BY SoDon DESC, TongTien DESC LIMIT ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                String hoTen = rs.getString("hoTen");
                m.put("hoTen", hoTen);
                m.put("soDon", rs.getInt("SoDon"));
                m.put("tongTien", rs.getDouble("TongTien"));
                String[] parts = hoTen != null ? hoTen.split(" ") : new String[]{"?"};
                String initials = parts.length >= 2
                    ? "" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)
                    : (hoTen != null && hoTen.length() > 0 ? hoTen.substring(0, 1) : "?");
                m.put("initials", initials.toUpperCase());
                list.add(m);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Phân bổ đơn theo số sao (cho star chart đánh giá)
     * Trả về int[6] — index 1..5 là số lượng đánh giá từng sao
     */
    public int[] thongKeSao() {
        int[] arr = new int[6];
        String sql = "SELECT SoSao, COUNT(*) AS SoLuong FROM tbldanhgia " +
                     "WHERE TrangThai = 1 GROUP BY SoSao";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int sao = rs.getInt("SoSao");
                if (sao >= 1 && sao <= 5) arr[sao] = rs.getInt("SoLuong");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return arr;
    }
}
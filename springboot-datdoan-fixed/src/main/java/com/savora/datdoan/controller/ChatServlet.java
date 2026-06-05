package com.savora.datdoan.controller;

import com.savora.datdoan.repository.TinNhanDAO;
import com.savora.datdoan.entity.TinNhan;
import com.savora.datdoan.entity.TaiKhoan;
import com.savora.datdoan.security.CustomUserDetails;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@WebServlet("/chat")
public class ChatServlet extends HttpServlet {

    private final TinNhanDAO dao = new TinNhanDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("application/json;charset=UTF-8");
        String action = req.getParameter("action");
        if (action == null) action = "";

        TaiKhoan tk = getLogin(req);
        if (tk == null) { res.setStatus(401); res.getWriter().write("{\"error\":\"unauthorized\"}"); return; }

        PrintWriter out = res.getWriter();

        switch (action) {

            case "history": {
                String email = isStaff(tk) ? req.getParameter("email") : tk.getEmail();
                if (email == null || email.isEmpty()) { out.write("[]"); return; }

                if (!isStaff(tk)) {
                    dao.danhDauDaDocChoKhach(email);
                } else {
                    dao.danhDauDaDoc(email);
                }

                List<TinNhan> list = dao.getHoiThoai(email);
                out.write(toJsonArray(list));
                break;
            }

            case "unread": {
                String email = tk.getEmail();
                int cnt = dao.demChuaDocCuaKhach(email);
                out.write("{\"count\":" + cnt + "}");
                break;
            }

            case "khachList": {
                if (!isStaff(tk)) { res.setStatus(403); out.write("{\"error\":\"forbidden\"}"); return; }
                List<Map<String, Object>> list = dao.getDanhSachKhach();
                out.write(khachListToJson(list));
                break;
            }

            case "adminUnread": {
                if (!isStaff(tk)) { res.setStatus(403); out.write("{\"error\":\"forbidden\"}"); return; }
                int cnt = dao.demChuaDoc();
                out.write("{\"count\":" + cnt + "}");
                break;
            }

            case "ordersByEmail": {
                if (!isStaff(tk)) { res.setStatus(403); out.write("{\"error\":\"forbidden\"}"); return; }
                String email = req.getParameter("email");
                if (email == null || email.isEmpty()) { out.write("[]"); return; }
                out.write(ordersToJson(getOrdersByEmail(email)));
                break;
            }

            case "orders": {
                String email = tk.getEmail();
                List<Map<String, Object>> orders = getRecentOrders(email);
                out.write(ordersToJson(orders));
                break;
            }

            // ── LẤY EMAIL KHÁCH TỪ MÃ ĐƠN HÀNG — dùng cho Khiếu nại → Tin nhắn ──
            case "emailByDon": {
                if (!isStaff(tk)) { res.setStatus(403); out.write("{\"error\":\"forbidden\"}"); return; }
                String maDon = req.getParameter("maDonHang");
                String email = null;
                if (maDon != null && !maDon.isEmpty()) {
                    email = getEmailByMaDonHang(maDon);
                }
                if (email != null) {
                    out.write("{\"email\":\"" + esc(email) + "\"}");
                } else {
                    out.write("{\"email\":null}");
                }
                break;
            }

            // ── TOP MÓN ĐƯỢC YÊU THÍCH — dùng cho tư vấn AI ──────────────
            case "topRated": {
                out.write(getTopRatedJson());
                break;
            }

            default:
                out.write("{\"error\":\"unknown action\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setContentType("application/json;charset=UTF-8");
        String action = req.getParameter("action");
        TaiKhoan tk = getLogin(req);
        if (tk == null) { res.setStatus(401); return; }
        PrintWriter out = res.getWriter();

        if ("daDoc".equals(action)) {
            String email = req.getParameter("email");
            if (email != null && isStaff(tk)) dao.danhDauDaDoc(email);
            out.write("{\"ok\":true}");
        } else {
            out.write("{\"error\":\"unknown\"}");
        }
    }

    // ── Helpers ─────────────────────────────────────────────────────────

    /**
     * Lấy thông tin người dùng hiện tại từ Spring Security.
     * Trả về TaiKhoan giả (email + vaiTro) để các đoạn code cũ dùng được.
     * Hỗ trợ cả TaiKhoan session cũ (nếu có) lẫn CustomUserDetails của Spring Security.
     */
    private TaiKhoan getLogin(HttpServletRequest req) {
        // Ưu tiên Spring Security context (dùng cho cả Admin và NhanVien)
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()
                    && auth.getPrincipal() instanceof CustomUserDetails userDetails) {
                TaiKhoan tk = new TaiKhoan();
                // Admin
                if (userDetails.isAdmin() && userDetails.getTaiKhoan() != null) {
                    return userDetails.getTaiKhoan();
                }
                // NhanVien — tạo TaiKhoan tạm với vaiTro NHANVIEN
                if (userDetails.isNhanVien() && userDetails.getNhanVien() != null) {
                    tk.setEmail(userDetails.getNhanVien().getEmail());
                    tk.setVaiTro("NHANVIEN");
                    return tk;
                }
            }
        } catch (Exception ignored) {}

        // Fallback: session cũ (taikhoan attribute)
        HttpSession s = req.getSession(false);
        return s == null ? null : (TaiKhoan) s.getAttribute("taikhoan");
    }

    /** Admin thuần tuý (vaiTro ADMIN) */
    private boolean isAdmin(TaiKhoan tk) {
        return tk != null && "ADMIN".equalsIgnoreCase(tk.getVaiTro());
    }

    /** Admin HOẶC NhanVien — dùng để mở khóa các endpoint cần quyền staff */
    private boolean isStaff(TaiKhoan tk) {
        if (tk == null) return false;
        String vt = tk.getVaiTro();
        return "ADMIN".equalsIgnoreCase(vt) || "NHANVIEN".equalsIgnoreCase(vt);
    }

    // ── Thêm field "loai" vào JSON trả về cho client ──────────────────
    private String toJsonArray(List<TinNhan> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            TinNhan t = list.get(i);
            if (i > 0) sb.append(",");
            String loai = t.getLoai() != null ? t.getLoai() : "TEXT";
            sb.append("{");
            sb.append("\"id\":").append(t.getId()).append(",");
            sb.append("\"nguoiGui\":\"").append(esc(t.getNguoiGui())).append("\",");
            // ORDER_CARD / COMPLAINT_CARD: noiDung là JSON thuần — nhúng thẳng, không wrap trong string
            if ("ORDER_CARD".equals(loai) || "COMPLAINT_CARD".equals(loai)) {
                String nd = t.getNoiDung();
                boolean looksLikeJson = nd != null && (nd.trim().startsWith("{") || nd.trim().startsWith("["));
                if (looksLikeJson) {
                    sb.append("\"noiDung\":").append(nd).append(",");
                } else {
                    sb.append("\"noiDung\":\"").append(esc(nd)).append("\",");
                }
            } else {
                sb.append("\"noiDung\":\"").append(esc(t.getNoiDung())).append("\",");
            }
            sb.append("\"loai\":\"").append(esc(loai)).append("\",");
            sb.append("\"thoiGian\":\"").append(formatTime(t.getThoiGian())).append("\",");
            sb.append("\"daDoc\":").append(t.isDaDoc());
            sb.append("}");
        }
        sb.append("]");
        return sb.toString();
    }

    private String khachListToJson(List<Map<String, Object>> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Map<String, Object> row = list.get(i);
            if (i > 0) sb.append(",");
            sb.append("{");
            sb.append("\"emailKhach\":\"").append(esc(str(row.get("emailKhach")))).append("\",");
            sb.append("\"hoTen\":\"").append(esc(str(row.get("hoTen")))).append("\",");
            sb.append("\"noiDungCuoi\":\"").append(esc(str(row.get("noiDungCuoi")))).append("\",");
            Object tg = row.get("thoiGianCuoi");
            sb.append("\"thoiGianCuoi\":\"").append(tg != null ? formatTime((java.sql.Timestamp)tg) : "").append("\",");
            sb.append("\"soChuaDoc\":").append(row.get("soChuaDoc"));
            sb.append("}");
        }
        sb.append("]");
        return sb.toString();
    }

    private String formatTime(java.sql.Timestamp ts) {
        if (ts == null) return "";
        java.time.LocalDateTime ldt = ts.toLocalDateTime();
        return ldt.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm dd/MM"));
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private String str(Object o) { return o == null ? "" : o.toString(); }

    // ── Lấy đơn hàng gần đây của khách ──────────────────────────────────
    private List<Map<String, Object>> getRecentOrders(String email) {
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        String sql = "SELECT dh.DonHangId, dh.TrangThai, dh.TongTien, "
                   + "       DATE_FORMAT(dh.NgayCapNhat,'%d/%m/%Y') AS NgayDat, "
                   + "       dh.DiaChi, dh.GhiChu, "
                   + "       GROUP_CONCAT(m.TenMon ORDER BY ct.Id SEPARATOR '||') AS TenMonList, "
                   + "       GROUP_CONCAT(ct.SoLuong ORDER BY ct.Id SEPARATOR '||') AS SoLuongList, "
                   + "       GROUP_CONCAT(ct.DonGia  ORDER BY ct.Id SEPARATOR '||') AS DonGiaList "
                   + "FROM tbldonhang dh "
                   + "JOIN taikhoan tk ON dh.TaiKhoanId = tk.id "
                   + "LEFT JOIN tbldonhangchitiet ct ON dh.DonHangId = ct.DonHangId "
                   + "LEFT JOIN tblMonAn m ON ct.MonAnId = m.MonAnId "
                   + "WHERE tk.email = ? "
                   + "GROUP BY dh.DonHangId "
                   + "ORDER BY dh.DonHangId DESC LIMIT 5";
        try (java.sql.Connection c = new com.savora.datdoan.util.DBContext().getConnection();
             java.sql.PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapOrderRow(rs));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    private List<Map<String, Object>> getOrdersByEmail(String email) {
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        String sql = "SELECT dh.DonHangId, dh.TrangThai, dh.TongTien, "
                   + "       DATE_FORMAT(dh.NgayCapNhat,'%d/%m/%Y') AS NgayDat, "
                   + "       dh.DiaChi, dh.GhiChu, "
                   + "       GROUP_CONCAT(m.TenMon ORDER BY ct.Id SEPARATOR '||') AS TenMonList, "
                   + "       GROUP_CONCAT(ct.SoLuong ORDER BY ct.Id SEPARATOR '||') AS SoLuongList, "
                   + "       GROUP_CONCAT(ct.DonGia  ORDER BY ct.Id SEPARATOR '||') AS DonGiaList "
                   + "FROM tbldonhang dh "
                   + "JOIN taikhoan tk ON dh.TaiKhoanId = tk.id "
                   + "LEFT JOIN tbldonhangchitiet ct ON dh.DonHangId = ct.DonHangId "
                   + "LEFT JOIN tblMonAn m ON ct.MonAnId = m.MonAnId "
                   + "WHERE tk.email = ? "
                   + "GROUP BY dh.DonHangId "
                   + "ORDER BY dh.DonHangId DESC LIMIT 10";
        try (java.sql.Connection c = new com.savora.datdoan.util.DBContext().getConnection();
             java.sql.PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapOrderRow(rs));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    private Map<String, Object> mapOrderRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        Map<String, Object> row = new java.util.LinkedHashMap<>();
        row.put("donHangId", rs.getLong("DonHangId"));
        row.put("trangThai", rs.getInt("TrangThai"));
        row.put("tongTien",  rs.getDouble("TongTien"));
        row.put("ngayDat",   rs.getString("NgayDat"));
        row.put("diaChi",    rs.getString("DiaChi"));
        row.put("ghiChu",    rs.getString("GhiChu"));

        List<Map<String, Object>> chiTiet = new java.util.ArrayList<>();
        String tenMonList  = rs.getString("TenMonList");
        String soLuongList = rs.getString("SoLuongList");
        String donGiaList  = rs.getString("DonGiaList");
        if (tenMonList != null) {
            String[] tenMons  = tenMonList.split("\\|\\|");
            String[] soLuongs = soLuongList != null ? soLuongList.split("\\|\\|") : new String[0];
            String[] donGias  = donGiaList  != null ? donGiaList.split("\\|\\|")  : new String[0];
            for (int i = 0; i < tenMons.length; i++) {
                Map<String, Object> ct = new java.util.LinkedHashMap<>();
                ct.put("tenMon",  tenMons[i].trim());
                ct.put("soLuong", i < soLuongs.length ? Integer.parseInt(soLuongs[i].trim()) : 1);
                ct.put("donGia",  i < donGias.length  ? Double.parseDouble(donGias[i].trim()) : 0.0);
                chiTiet.add(ct);
            }
        }
        row.put("chiTietDonHang", chiTiet);
        return row;
    }

    @SuppressWarnings("unchecked")
    private String ordersToJson(List<Map<String, Object>> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Map<String, Object> r = list.get(i);
            if (i > 0) sb.append(",");
            sb.append("{");
            sb.append("\"donHangId\":").append(r.get("donHangId")).append(",");
            sb.append("\"trangThai\":").append(r.get("trangThai")).append(",");
            sb.append("\"tongTien\":").append(r.get("tongTien")).append(",");
            sb.append("\"ngayDat\":\"").append(esc(str(r.get("ngayDat")))).append("\",");
            sb.append("\"diaChi\":\"").append(esc(str(r.get("diaChi")))).append("\",");
            sb.append("\"ghiChu\":\"").append(esc(str(r.get("ghiChu")))).append("\",");
            List<Map<String, Object>> ct = (List<Map<String, Object>>) r.get("chiTietDonHang");
            sb.append("\"chiTietDonHang\":[");
            if (ct != null) {
                for (int j = 0; j < ct.size(); j++) {
                    if (j > 0) sb.append(",");
                    sb.append("{\"tenMon\":\"").append(esc(str(ct.get(j).get("tenMon")))).append("\",");
                    sb.append("\"soLuong\":").append(ct.get(j).get("soLuong")).append(",");
                    sb.append("\"donGia\":").append(ct.get(j).get("donGia")).append("}");
                }
            }
            sb.append("]}");
        }
        sb.append("]");
        return sb.toString();
    }

    // ── Lấy email khách hàng từ mã đơn hàng (VD: "DH47") ─────────────
    private String getEmailByMaDonHang(String maDonHang) {
        // Thử tìm theo cột MaDonHang trước, nếu không có thì dùng CONCAT('DH', DonHangId)
        String sql = "SELECT tk.email "
                   + "FROM tbldonhang dh "
                   + "JOIN taikhoan tk ON tk.id = dh.TaiKhoanId "
                   + "WHERE CONCAT('DH', dh.DonHangId) = ? "
                   + "LIMIT 1";
        try (java.sql.Connection c = new com.savora.datdoan.util.DBContext().getConnection();
             java.sql.PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maDonHang);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("email");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // ── Lấy top 5 món được đánh giá cao nhất từ DB ────────────────────
    private String getTopRatedJson() {
        String sql = "SELECT m.MonAnId, m.TenMon, m.HinhAnh, m.DonGia, "
                   + "       AVG(dg.SoSao)       AS avg, "
                   + "       COUNT(dg.DanhGiaId) AS cnt "
                   + "FROM tblDanhGia dg "
                   + "JOIN tblMonAn m ON dg.MonAnId = m.MonAnId "
                   + "GROUP BY m.MonAnId, m.TenMon, m.HinhAnh, m.DonGia "
                   + "HAVING COUNT(dg.DanhGiaId) >= 1 "
                   + "ORDER BY avg DESC, cnt DESC "
                   + "LIMIT 5";
        StringBuilder sb = new StringBuilder("[");
        try (java.sql.Connection c = new com.savora.datdoan.util.DBContext().getConnection();
             java.sql.PreparedStatement ps = c.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            int i = 0;
            while (rs.next()) {
                if (i++ > 0) sb.append(",");
                sb.append("{");
                sb.append("\"monAnId\":").append(rs.getInt("MonAnId")).append(",");
                sb.append("\"tenMon\":\"").append(esc(rs.getString("TenMon"))).append("\",");
                sb.append("\"hinhAnh\":\"").append(esc(rs.getString("HinhAnh"))).append("\",");
                sb.append("\"giaBan\":").append(rs.getDouble("DonGia")).append(",");
                sb.append("\"avg\":").append(String.format("%.1f", rs.getDouble("avg"))).append(",");
                sb.append("\"count\":").append(rs.getInt("cnt"));
                sb.append("}");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        sb.append("]");
        return sb.toString();
    }
}
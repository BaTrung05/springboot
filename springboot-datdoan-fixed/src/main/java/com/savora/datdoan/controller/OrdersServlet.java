package com.savora.datdoan.controller;

import com.savora.datdoan.repository.DanhGiaDAO;
import com.savora.datdoan.repository.DonHangDAO;
import com.savora.datdoan.repository.KhieuNaiDAO;
import com.savora.datdoan.repository.TinNhanDAO;
import com.savora.datdoan.entity.DanhGia;
import com.savora.datdoan.entity.DonHang;
import com.savora.datdoan.entity.DonHangChiTiet;
import com.savora.datdoan.entity.KhieuNai;
import com.savora.datdoan.entity.TinNhan;
import com.savora.datdoan.entity.TaiKhoan;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/orders")
@MultipartConfig
public class OrdersServlet extends HttpServlet {

    private KhieuNaiDAO khieuNaiDAO = new KhieuNaiDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");

        HttpSession session = req.getSession();
        TaiKhoan acc = (TaiKhoan) session.getAttribute("taikhoan");

        String action = req.getParameter("action");

        if ("history".equals(action)) {
            if (acc == null) { resp.getWriter().write("[]"); return; }
            DonHangDAO dao = new DonHangDAO();
            List<DonHang> list = dao.getLichSuDonHangTheoUser(acc.getTaiKhoanId());
            resp.getWriter().write(toJson(list));
            return;
        }
        if ("xem-khieunai".equals(action)) {
            String maDonHang = req.getParameter("maDonHang");
            KhieuNai kn = null;
            try { kn = khieuNaiDAO.getByMaDonHang(maDonHang); } catch (Exception e) { e.printStackTrace(); }
            if (kn == null) {
                resp.getWriter().write("{\"status\":\"not_found\"}");
            } else {
                boolean isTuChoi = "Từ chối xử lý".equals(kn.getTrangThai());
                resp.getWriter().write("{"
                    + "\"trangThai\":\""  + esc(kn.getTrangThai())  + "\","
                    + "\"loaiVanDe\":\""  + esc(kn.getLoaiVanDe())  + "\","
                    + "\"moTa\":\""       + esc(kn.getMoTa())        + "\","
                    + "\"phanHoi\":\""    + (isTuChoi ? "" : esc(kn.getPhanHoi())) + "\","
                    + "\"lyDoTuChoi\":\"" + (isTuChoi ? esc(kn.getPhanHoi()) : "") + "\","
                    + "\"thoiGian\":\""   + esc(kn.getThoiGian() != null ? kn.getThoiGian().toString() : "") + "\""
                    + "}");
            }
            return;
        }
        if (acc == null) { resp.getWriter().write("[]"); return; }
        DonHangDAO dao = new DonHangDAO();
        List<DonHang> list = dao.getDonHangHienThiTheoUser(acc.getTaiKhoanId());
        resp.getWriter().write(toJson(list));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String action = req.getParameter("action");

        // ── XỬ LÝ ĐÁNH GIÁ MÓN ĂN ──────────────────────────────────────────
        if ("danhGia".equals(action)) {
            HttpSession session = req.getSession();
            TaiKhoan acc = (TaiKhoan) session.getAttribute("taikhoan");
            if (acc == null) {
                resp.getWriter().write("{\"status\":\"error\",\"message\":\"Chưa đăng nhập\"}");
                return;
            }
            try {
                int monAnId    = Integer.parseInt(req.getParameter("monAnId"));
                int donHangId  = Integer.parseInt(req.getParameter("donHangId"));
                int soSao      = Integer.parseInt(req.getParameter("soSao"));
                String noiDung = req.getParameter("ghiChu");

                DanhGia dg = new DanhGia();
                dg.setTaiKhoanId(acc.getTaiKhoanId());
                dg.setMonAnId(monAnId);
                dg.setDonHangId(donHangId);
                dg.setSoSao(soSao);
                dg.setNoiDung(noiDung != null ? noiDung : "");

                DanhGiaDAO danhGiaDAO = new DanhGiaDAO();
                boolean ok = danhGiaDAO.insert(dg);
                resp.getWriter().write(ok
                    ? "{\"status\":\"ok\"}"
                    : "{\"status\":\"error\",\"message\":\"Lưu đánh giá thất bại\"}");
            } catch (Exception e) {
                e.printStackTrace();
                resp.getWriter().write("{\"status\":\"error\",\"message\":\"Lỗi server\"}");
            }
            return;
        }

        // ── XỬ LÝ GỬI KHIẾU NẠI ────────────────────────────────────────────
        if ("gui-khieunai".equals(action)) {
            HttpSession sess  = req.getSession(false);
            TaiKhoan tk       = (sess != null) ? (TaiKhoan) sess.getAttribute("taikhoan") : null;
            String tenKhach   = (tk != null && tk.getHoTen() != null) ? tk.getHoTen() : "Khách";

            KhieuNai kn = new KhieuNai();
            kn.setMaDonHang(req.getParameter("maDonHang"));
            kn.setTenKhachHang(tenKhach);
            kn.setLoaiVanDe(req.getParameter("loaiVanDe"));
            kn.setMoTa(req.getParameter("moTa"));

            // ── Upload ảnh (nếu có) ──────────────────────────────────────
            try {
                Part imgPart = req.getPart("hinhAnh");
                if (imgPart != null && imgPart.getSize() > 0) {
                    String fileName = System.currentTimeMillis() + "_"
                        + imgPart.getSubmittedFileName().replaceAll("[^a-zA-Z0-9._-]", "_");
                    String uploadDir = getServletContext().getRealPath("/images/khieunai/");
                    java.io.File dir = new java.io.File(uploadDir);
                    if (!dir.exists()) dir.mkdirs();
                    imgPart.write(uploadDir + fileName);
                    kn.setHinhAnh("/images/khieunai/" + fileName);
                }
            } catch (Exception ignored) {}

            try {
                khieuNaiDAO.insert(kn);
            } catch (Exception e) {
                e.printStackTrace();
                resp.getWriter().write("{\"status\":\"error\",\"message\":\"Lưu khiếu nại thất bại\"}");
                return;
            }

            // ── Lưu vào tin_nhan (không ảnh hưởng response nếu lỗi) ─────
            try {
                String senderEmail = (tk != null && tk.getEmail() != null)
                    ? tk.getEmail() : ("GUEST_" + kn.getMaDonHang());
                String knJson = "{\"maDonHang\":\"" + esc(kn.getMaDonHang())
                              + "\",\"loaiVanDe\":\"" + esc(kn.getLoaiVanDe()) + "\"}";
                TinNhan tn = new TinNhan(senderEmail, "ADMIN", knJson);
                tn.setLoai("COMPLAINT_CARD");
                new TinNhanDAO().insert(tn);
            } catch (Exception e) {
                e.printStackTrace(); // log nhưng không block
            }
            resp.setContentType("application/json");   // ← THÊM DÒNG NÀY
            resp.setCharacterEncoding("UTF-8");   
            resp.getWriter().write("{\"status\":\"ok\"}");
            return;
        }

        // ── CÁC ACTION CÒN LẠI (sửa / hủy đơn) ─────────────────────────────
        DonHangDAO dao = new DonHangDAO();
        try {
            int donHangId = Integer.parseInt(req.getParameter("donHangId"));
            DonHang dh = dao.getById(donHangId);

            if (dh == null) {
                resp.getWriter().write("{\"status\":\"error\",\"message\":\"Không tìm thấy đơn hàng\"}");
                return;
            }
            if (dh.getTrangThai() != 0) {
                resp.getWriter().write("{\"status\":\"error\",\"message\":\"Đơn đã được xác nhận, không thể thay đổi\"}");
                return;
            }

            if ("updateDonHang".equals(action)) {
                String tenKhach = req.getParameter("tenKhach");
                String diaChi   = req.getParameter("diaChi");
                String ghiChu   = req.getParameter("ghiChu");
                String hinhThuc = req.getParameter("hinhThuc");
                boolean ok = dao.updateThongTin(donHangId, tenKhach, diaChi, ghiChu, hinhThuc);
                resp.getWriter().write(ok
                    ? "{\"status\":\"ok\"}"
                    : "{\"status\":\"error\",\"message\":\"Cập nhật thất bại\"}");

            } else if ("cancelDonHang".equals(action)) {
                boolean ok = dao.updateTrangThai(donHangId, 4);
                resp.getWriter().write(ok
                    ? "{\"status\":\"ok\"}"
                    : "{\"status\":\"error\",\"message\":\"Hủy đơn thất bại\"}");

            } else {
                resp.getWriter().write("{\"status\":\"error\",\"message\":\"Action không hợp lệ\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().write("{\"status\":\"error\",\"message\":\"Lỗi server\"}");
        }
    }

    private String toJson(List<DonHang> list) {
        DonHangDAO dao = new DonHangDAO();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            DonHang o = list.get(i);
            if (i > 0) sb.append(",");

            List<DonHangChiTiet> chiTiet = dao.getChiTietByDonHangId(o.getDonHangId());
            StringBuilder ctSb = new StringBuilder("[");
            for (int j = 0; j < chiTiet.size(); j++) {
                DonHangChiTiet ct = chiTiet.get(j);
                if (j > 0) ctSb.append(",");
                ctSb.append("{")
                    .append("\"chiTietId\":").append(ct.getChiTietId()).append(",")
                    .append("\"monAnId\":").append(ct.getMonAnId()).append(",")
                    .append("\"soLuong\":").append(ct.getSoLuong()).append(",")
                    .append("\"donGia\":").append(ct.getDonGia()).append(",")
                    .append("\"tenMon\":\"").append(esc(ct.getTenMon())).append("\",")
                    .append("\"hinhAnh\":\"").append(esc(ct.getHinhAnh() != null ? ct.getHinhAnh() : "")).append("\",")
                    .append("\"phanHoi\":\"").append(esc(ct.getPhanHoi() != null ? ct.getPhanHoi() : "")).append("\",")
                    .append("\"daDanhGia\":").append(ct.isDaDanhGia())
                    .append("}");
            }
            ctSb.append("]");

            sb.append("{")
              .append("\"donHangId\":").append(o.getDonHangId()).append(",")
              .append("\"tenKhach\":\"").append(esc(o.getTenKhach())).append("\",")
              .append("\"sdt\":\"").append(esc(o.getSdt())).append("\",")
              .append("\"diaChi\":\"").append(esc(o.getDiaChi())).append("\",")
              .append("\"hinhThuc\":\"").append(esc(o.getHinhThuc())).append("\",")
              .append("\"ghiChu\":\"").append(esc(o.getGhiChu())).append("\",")
              .append("\"tongTien\":").append(o.getTongTien()).append(",")
              .append("\"trangThai\":").append(o.getTrangThai()).append(",")
              .append("\"taiKhoanId\":").append(o.getTaiKhoanId()).append(",")
              .append("\"ngayCapNhat\":\"").append(o.getNgayCapNhat() != null ? o.getNgayCapNhat().toString() : "").append("\",")
              .append("\"chiTietDonHang\":").append(ctSb).append(",");

            // Lấy khiếu nại của đơn hàng
            try {
                KhieuNai kn = khieuNaiDAO.getByMaDonHang("DH" + o.getDonHangId());
                if (kn != null) {
                    boolean isTuChoi = "Từ chối xử lý".equals(kn.getTrangThai());
                    sb.append("\"khieuNai\":{")
                      .append("\"trangThai\":\"").append(esc(kn.getTrangThai())).append("\",")
                      .append("\"loaiVanDe\":\"").append(esc(kn.getLoaiVanDe())).append("\",")
                      .append("\"lyDoTuChoi\":\"").append(isTuChoi ? esc(kn.getPhanHoi()) : "").append("\"")
                      .append("}");
                } else {
                    sb.append("\"khieuNai\":null");
                }
            } catch (Exception e) {
                sb.append("\"khieuNai\":null");
            }

            sb.append("}");
        }
        return sb.append("]").toString();
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
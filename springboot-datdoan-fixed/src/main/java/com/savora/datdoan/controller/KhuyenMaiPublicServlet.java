package com.savora.datdoan.controller;

import com.savora.datdoan.repository.KhuyenMaiDAO;
import com.savora.datdoan.entity.KhuyenMai;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@WebServlet("/khuyen-mai-public")
public class KhuyenMaiPublicServlet extends HttpServlet {

    private KhuyenMaiDAO dao = new KhuyenMaiDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setContentType("application/json; charset=UTF-8");
        try {
            List<KhuyenMai> list = dao.getAll(null, null, "ACTIVE");

            Date now = new Date();
         // Thay đoạn list.removeIf cũ bằng đoạn này:
            long nowMs = System.currentTimeMillis();
            list.removeIf(km -> {
                boolean chuaBatDau = (km.getNgayBatDau() != null && km.getNgayBatDau().getTime() > nowMs);
                boolean daKetThuc = (km.getNgayKetThuc() != null && km.getNgayKetThuc().getTime() < nowMs);
                boolean hetLuot = (km.getTongLuotDung() != null && km.getSoLuotDaDung() >= km.getTongLuotDung());
                return chuaBatDau || daKetThuc || hetLuot;
            });
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                KhuyenMai k = list.get(i);
                if (i > 0) sb.append(",");
                sb.append("{")
                  .append("\"maCode\":\"").append(esc(k.getMaCode())).append("\",")
                  .append("\"tenChienDich\":\"").append(esc(k.getTenChienDich())).append("\",")
                  .append("\"loaiGiam\":\"").append(esc(k.getLoaiGiam())).append("\",")
                  .append("\"giaTriGiam\":").append(k.getGiaTriGiam()).append(",")
                  .append("\"giamToiDa\":").append(k.getGiamToiDa() != null ? k.getGiamToiDa() : "null").append(",")
                  .append("\"donHangToiThieu\":").append(k.getDonHangToiThieu() != null ? k.getDonHangToiThieu() : "null").append(",")
                  .append("\"tongLuotDung\":").append(k.getTongLuotDung() != null ? k.getTongLuotDung() : "null").append(",")
                  .append("\"soLuotDaDung\":").append(k.getSoLuotDaDung()).append(",")
                  .append("\"doiTuong\":\"").append(esc(k.getDoiTuong())).append("\"")
                  .append("}");
            }
            sb.append("]");
            res.getWriter().write(sb.toString());

        } catch (Exception e) {
            e.printStackTrace();
            res.getWriter().write("[]");
        }
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\","\\\\").replace("\"","\\\"")
                .replace("\n","\\n").replace("\r","\\r");
    }
}
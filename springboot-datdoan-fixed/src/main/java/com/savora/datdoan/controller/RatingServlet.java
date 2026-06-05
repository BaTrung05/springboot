package com.savora.datdoan.controller;

import com.savora.datdoan.util.DBContext;
import com.savora.datdoan.repository.DanhGiaDAO;
import com.savora.datdoan.entity.DanhGia;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.List;

@WebServlet("/rating")
public class RatingServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");

        String action = req.getParameter("action");

        // ── action=topAll: top món có rating cao nhất, TOÀN BỘ phong cách ──
        if ("topAll".equals(action)) {
            String sql =
                "SELECT m.MonAnId, m.TenMon, m.HinhAnh, " +
                "       AVG(d.SoSao) AS avg, COUNT(d.DanhGiaId) AS cnt " +
                "FROM tblmonan m " +
                "JOIN tbldanhgia d ON d.MonAnId = m.MonAnId " +
                "WHERE m.IsActive = 1 " +
                "AND m.HinhAnh IS NOT NULL AND m.HinhAnh != '' " +
                "GROUP BY m.MonAnId, m.TenMon, m.HinhAnh " +
                "HAVING cnt > 0 " +
                "ORDER BY avg DESC, cnt DESC " +
                "LIMIT 10";
            try (Connection conn = new DBContext().getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                StringBuilder sb = new StringBuilder("[");
                boolean first = true;
                while (rs.next()) {
                    if (!first) sb.append(",");
                    first = false;
                    String hinh = rs.getString("HinhAnh");
                    sb.append("{")
                      .append("\"monAnId\":").append(rs.getInt("MonAnId")).append(",")
                      .append("\"tenMon\":\"").append(esc(rs.getString("TenMon"))).append("\",")
                      .append("\"hinhAnh\":\"").append(esc(hinh != null ? hinh : "")).append("\",")
                      .append("\"avg\":").append(String.format("%.1f", rs.getDouble("avg"))).append(",")
                      .append("\"count\":").append(rs.getInt("cnt"))
                      .append("}");
                }
                sb.append("]");
                resp.getWriter().write(sb.toString());
            } catch (Exception e) {
                e.printStackTrace();
                resp.getWriter().write("[]");
            }
            return;
        }

        // ── Lấy rating theo monAnId (giữ nguyên logic cũ) ──
        String monAnIdStr = req.getParameter("monAnId");
        if (monAnIdStr == null) {
            resp.getWriter().write("{\"avg\":0,\"count\":0,\"list\":[]}");
            return;
        }

        try {
            int monAnId = Integer.parseInt(monAnIdStr);
            DanhGiaDAO dao = new DanhGiaDAO();
            double avg   = dao.trungBinhSaoTheoMon(monAnId);
            int count    = dao.demTheoMon(monAnId);
            List<DanhGia> list = dao.getByMonAnId(monAnId);

            StringBuilder sb = new StringBuilder();
            sb.append("{")
              .append("\"avg\":").append(String.format("%.1f", avg)).append(",")
              .append("\"count\":").append(count).append(",")
              .append("\"list\":[");

            for (int i = 0; i < list.size(); i++) {
                DanhGia dg = list.get(i);
                if (i > 0) sb.append(",");
                sb.append("{")
                  .append("\"hoTen\":\"").append(esc(dg.getHoTen())).append("\",")
                  .append("\"soSao\":").append(dg.getSoSao()).append(",")
                  .append("\"noiDung\":\"").append(esc(dg.getNoiDung())).append("\",")
                  .append("\"phanHoi\":\"").append(esc(dg.getPhanHoi() != null ? dg.getPhanHoi() : "")).append("\",")
                  .append("\"thoiGian\":\"").append(dg.getThoiGian() != null ? dg.getThoiGian().toString().substring(0,16) : "").append("\"")
                  .append("}");
            }
            sb.append("]}");
            resp.getWriter().write(sb.toString());

        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().write("{\"avg\":0,\"count\":0,\"list\":[]}");
        }
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
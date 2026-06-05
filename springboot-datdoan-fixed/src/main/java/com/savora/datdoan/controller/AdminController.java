package com.savora.datdoan.controller;

import com.savora.datdoan.repository.*;
import com.savora.datdoan.service.*;
import com.savora.datdoan.repository.KhachHangDAO.KhachHangDTO;
import com.savora.datdoan.entity.*;
import com.savora.datdoan.security.CustomUserDetails;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    // ── Inject DAO qua Spring DI ──────────────────────────────────────────
    @Autowired private AdminMonAnService  adminMonAnService;
    @Autowired private ThucDonService      thucDonService;
    @Autowired private DonHangService    donHangService;
    @Autowired private KhuyenMaiService khuyenMaiService;
    @Autowired private DanhGiaService      danhGiaService;
    @Autowired private TinNhanService      tinNhanService;
    @Autowired private KhachHangService    khachHangService;
    @Autowired private DanhMucService    danhMucService;
    @Autowired private HangThanhVienService hangThanhVienService;
    @Autowired private PhongCachService  phongCachService;
    @Autowired private KhieuNaiService     khieuNaiService;
    @Autowired private NhanVienService     nhanVienService;

    /** Thư mục lưu ảnh upload — cấu hình trong application.properties */
    @Value("${upload.dir:src/main/resources/static/images/}")
    private String uploadDir;

    // ── Danh sách tất cả trang có thể phân quyền ─────────────────────────
    private static final List<String> ALL_PAGES = List.of(
        "monan","danhmuc","thucdon","donhang","danhgia","tinnhan","khieunai","khuyenmai","khachhang","hangtv"
    );

    // ── Kiểm tra quyền admin thuần tuý (chỉ dùng cho trang quản lý nhân viên) ──
    private boolean isAdmin(HttpSession session) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;
        Object principal = auth.getPrincipal();
        if (principal instanceof CustomUserDetails user) {
            return user.isAdmin();
        }
        return false;
    }

    // ── Kiểm tra quyền truy cập trang: admin được hết, nhân viên cần có quyền ──
    private boolean hasAccess(HttpSession session, String page) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;
        Object principal = auth.getPrincipal();
        if (principal instanceof CustomUserDetails user) {
            if (user.isAdmin()) return true;
            return user.hasQuyen(page);
        }
        return false;
    }

    // ══════════════════════════════════════════
    //  DASHBOARD
    // ══════════════════════════════════════════
    @GetMapping
    public String index(HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        return "redirect:/admin?action=dashboard";
    }

    @GetMapping(params = "action=dashboard")
    public String showDashboard(Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";

        double doanhThuHomNay     = donHangService.getDoanhThuHomNay();
        double doanhThuHomQua     = donHangService.getDoanhThuHomQua();
        double doanhThuThang      = donHangService.getDoanhThuThangNay();
        double doanhThuThangTruoc = donHangService.getDoanhThuThangTruoc();
        double doanhThuNam        = donHangService.getDoanhThuNamNay();

        double pctHomNay = doanhThuHomQua > 0
                ? (doanhThuHomNay - doanhThuHomQua) / doanhThuHomQua * 100 : 0;
        double pctThang = doanhThuThangTruoc > 0
                ? (doanhThuThang - doanhThuThangTruoc) / doanhThuThangTruoc * 100 : 0;

        model.addAttribute("doanhThuHomNay",     (long) doanhThuHomNay);
        model.addAttribute("doanhThuThang",      (long) doanhThuThang);
        model.addAttribute("doanhThuThangTruoc", (long) doanhThuThangTruoc);
        model.addAttribute("doanhThuNam",        (long) doanhThuNam);
        model.addAttribute("pctHomNay", Math.round(pctHomNay));
        model.addAttribute("pctThang",  Math.round(pctThang));

        int tongDon   = donHangService.getTongDonHang();
        int donHomNay = donHangService.getDonHomNay();
        Map<Integer, Integer> ttDon = donHangService.thongKeTrangThaiDon();

        model.addAttribute("tongDonHang",   tongDon);
        model.addAttribute("donHomNay",     donHomNay);
        model.addAttribute("donChoXacNhan", ttDon.getOrDefault(0, 0));
        model.addAttribute("donCheBien",    ttDon.getOrDefault(1, 0));
        model.addAttribute("donDangGiao",   ttDon.getOrDefault(2, 0));
        model.addAttribute("donHoanThanh",  ttDon.getOrDefault(3, 0));
        model.addAttribute("donHuy",        ttDon.getOrDefault(4, 0));

        double tiLeHuy = tongDon > 0 ? ttDon.getOrDefault(4, 0) * 100.0 / tongDon : 0;
        model.addAttribute("tiLeHuy", String.format("%.1f", tiLeHuy));

        Map<String, Double> dt7Ngay   = donHangService.getDoanhThu7Ngay();
        Map<String, Double> dt12Thang = donHangService.getDoanhThu12Thang();
        model.addAttribute("chartLabels7",  buildChartLabels(dt7Ngay));
        model.addAttribute("chartData7",    buildChartData(dt7Ngay));
        model.addAttribute("chartLabels12", buildChartLabels(dt12Thang));
        model.addAttribute("chartData12",   buildChartData(dt12Thang));

        int[] theoGio = donHangService.getThongKeTheoGio();
        StringBuilder dataGio = new StringBuilder("[");
        for (int i = 0; i < theoGio.length; i++) {
            dataGio.append(theoGio[i]);
            if (i < theoGio.length - 1) dataGio.append(",");
        }
        dataGio.append("]");
        model.addAttribute("chartDataGio", dataGio.toString());

        model.addAttribute("topMon",        donHangService.getTopMonBanChay(5));
        model.addAttribute("tongKhachHang", donHangService.getTongKhachHang());
        model.addAttribute("khachMoiTuan",  donHangService.getKhachMoiTuanNay());
        model.addAttribute("khachVip",      donHangService.getTopKhachVip(5));
        model.addAttribute("tongDanhGia",   danhGiaService.demTong());
        model.addAttribute("diemDanhGia",   String.format("%.1f", danhGiaService.trungBinhSao()));
        model.addAttribute("thongKeSao",    donHangService.thongKeSao());
        model.addAttribute("topRatedMon",   danhGiaService.getTopRatedMon(3));

        try {
            int tongKN = khieuNaiService.countTatCa();
            int daGQ   = khieuNaiService.countByTrangThai("Đã giải quyết");
            model.addAttribute("tongKhieuNai",    tongKN);
            model.addAttribute("knChuaXuLy",      khieuNaiService.countByTrangThai("Chưa xử lý"));
            model.addAttribute("knDangXuLy",      khieuNaiService.countByTrangThai("Đang xử lý"));
            model.addAttribute("knDaGiaiQuyet",   daGQ);
            model.addAttribute("knTuChoi",        khieuNaiService.countByTrangThai("Từ chối xử lý"));
            model.addAttribute("topLoaiKhieuNai", khieuNaiService.getTopLoaiVanDe(5));
            model.addAttribute("tiLeGiaiQuyet",   tongKN > 0 ? Math.round(daGQ * 100.0 / tongKN) : 0);
        } catch (Exception e) { e.printStackTrace(); }

        try {
            int hDong = khachHangService.countByHang("dong");
            int hBac  = khachHangService.countByHang("bac");
            int hVang = khachHangService.countByHang("vang");
            int hKC   = khachHangService.countByHang("kimcuong");
            model.addAttribute("hangDong",      hDong);
            model.addAttribute("hangBac",       hBac);
            model.addAttribute("hangVang",      hVang);
            model.addAttribute("hangKimCuong",  hKC);
            model.addAttribute("tongThanhVien", hDong + hBac + hVang + hKC);
        } catch (Exception e) { e.printStackTrace(); }

        return "admin/dashboard";
    }

    // ══════════════════════════════════════════
    //  QUẢN LÝ MÓN ĂN
    // ══════════════════════════════════════════
    @GetMapping(params = "action=monan")
    public String showMonAn(Model model, HttpSession session) {
        if (!hasAccess(session, "monan")) return "redirect:/login";
        String msg = (String) session.getAttribute("msg");
        if (msg != null) { model.addAttribute("msg", msg); session.removeAttribute("msg"); }
        model.addAttribute("danhSach", adminMonAnService.getAllMonAn());
        return "admin/monan";
    }

    @GetMapping(params = "action=monan-them")
    public String showFormThem(Model model, HttpSession session) {
        if (!hasAccess(session, "monan")) return "redirect:/login";
        model.addAttribute("listDanhMuc", danhMucService.getDanhMucHienThi());
        return "admin/monan-form";
    }

    @GetMapping(params = "action=monan-sua")
    public String showFormSua(@RequestParam int id, Model model, HttpSession session) {
        if (!hasAccess(session, "monan")) return "redirect:/login";
        model.addAttribute("mon", adminMonAnService.getById(id));
        model.addAttribute("listDanhMuc", danhMucService.getDanhMucHienThi());
        return "admin/monan-form";
    }

    @GetMapping(params = "action=monan-xoa")
    public String xoaMonAn(@RequestParam int id, HttpSession session) {
        if (!hasAccess(session, "monan")) return "redirect:/login";
        boolean ok = adminMonAnService.delete(id);
        session.setAttribute("msg", ok ? "success:Xóa món ăn thành công!" : "error:Xóa thất bại!");
        return "redirect:/admin?action=monan";
    }

    @PostMapping(params = "action=monan-them")
    public String themMonAn(@RequestParam Map<String, String> params,
                            @RequestParam(value = "hinhAnh", required = false) MultipartFile hinhAnhFile,
                            HttpSession session) {
        if (!hasAccess(session, "monan")) return "redirect:/login";
        MonAn m = buildMonAnFromParams(params);
        m.setHinhAnh(uploadAnh(hinhAnhFile, null));
        boolean ok = adminMonAnService.insert(m);
        session.setAttribute("msg", ok ? "success:Thêm món ăn thành công!" : "error:Thêm thất bại!");
        return "redirect:/admin?action=monan";
    }

    @PostMapping(params = "action=monan-sua")
    public String suaMonAn(@RequestParam Map<String, String> params,
                           @RequestParam(value = "hinhAnh", required = false) MultipartFile hinhAnhFile,
                           HttpSession session) {
        if (!hasAccess(session, "monan")) return "redirect:/login";
        MonAn m = buildMonAnFromParams(params);
        m.setMonAnId(Integer.parseInt(params.get("monAnId")));
        m.setHinhAnh(uploadAnh(hinhAnhFile, params.get("hinhAnhCu")));
        boolean ok = adminMonAnService.update(m);
        session.setAttribute("msg", ok ? "success:Cập nhật thành công!" : "error:Cập nhật thất bại!");
        return "redirect:/admin?action=monan";
    }

    // ══════════════════════════════════════════
    //  QUẢN LÝ THỰC ĐƠN
    // ══════════════════════════════════════════
    @GetMapping(params = "action=thucdon")
    public String showThucDon(@RequestParam(required = false) String phongCach,
                              Model model, HttpSession session) {
        if (!hasAccess(session, "thucdon")) return "redirect:/login";
        ThucDon td = thucDonService.getOrCreateThucDon();
        List<PhongCach> danhSachPC = phongCachService.getAll();
        if (phongCach == null || phongCach.isEmpty())
            phongCach = danhSachPC.isEmpty() ? "Asia" : danhSachPC.get(0).getMaPhongCach();

        String msg = (String) session.getAttribute("msg");
        if (msg != null) {
            String[] parts = msg.split(":", 2);
            model.addAttribute("msgType", parts[0]);
            model.addAttribute("msg", parts.length > 1 ? parts[1] : msg);
            session.removeAttribute("msg");
        }

        List<MonAn> danhSachMon = thucDonService.getAllMonAnVoiTrangThai(td.getMaThucDon(), phongCach);
        long soMonHienTai = danhSachMon.stream().filter(MonAn::isDaDang).count();
        Map<String, Integer> thongKe = thucDonService.thongKeTheoPhongCach(td.getMaThucDon());

        // soMonMap: số món đã đăng theo từng phong cách
        Map<String, Integer> soMonMap = new java.util.LinkedHashMap<>();
        for (PhongCach pc : danhSachPC) {
            soMonMap.put(pc.getMaPhongCach(), thongKe.getOrDefault(pc.getMaPhongCach(), 0));
        }

        // Emoji list cho modal
        List<String> danhSachEmoji = java.util.Arrays.asList(
            "🍜","🍣","🍕","🍔","🌮","🍱","🥗","🍛","🍝","🥘",
            "🍲","🥩","🍗","🍖","🦞","🦐","🐟","🥦","🍱","☕",
            "🍵","🥂","🍷","🍹","🧁","🍰","🎂","🍡","🌏","🌍"
        );

        model.addAttribute("thucDon",          td);
        model.addAttribute("phongCach",        phongCach);
        model.addAttribute("danhSachPC",       danhSachPC);
        model.addAttribute("phongCachList",    danhSachPC);  // alias cho HTML
        model.addAttribute("danhSachMon",      danhSachMon);
        model.addAttribute("soMonHienTai",     soMonHienTai);
        model.addAttribute("soMonMap",         soMonMap);
        model.addAttribute("thongKePhongCach", thongKe);
        model.addAttribute("danhSachEmoji",    danhSachEmoji);
     // Build map label cho JS (tránh lỗi Thymeleaf inline javascript)
        Map<String, String> pcLabelMap = new java.util.LinkedHashMap<>();
        for (PhongCach pc : danhSachPC) {
            pcLabelMap.put(pc.getMaPhongCach(), pc.getIcon() + " " + pc.getTenPhongCach());
        }
        model.addAttribute("pcLabelMap", pcLabelMap);
        return "admin/thucdon";
    }
    @GetMapping(params = "action=thucdon-go")
    public String goMon(@RequestParam int monAnId, @RequestParam String phongCach, HttpSession session) {
        if (!hasAccess(session, "thucdon")) return "redirect:/login";
        ThucDon td = thucDonService.getOrCreateThucDon();
        boolean ok = thucDonService.goMon(td.getMaThucDon(), monAnId, phongCach);
        session.setAttribute("msg", ok ? "success:Đã gỡ món khỏi thực đơn!" : "error:Gỡ thất bại!");
        return "redirect:/admin?action=thucdon&phongCach=" + phongCach;
    }

    @PostMapping(params = "action=thucdon-dang")
    @ResponseBody
    public String dangMon(@RequestParam int monAnId,
                          @RequestParam String phongCach,
                          @RequestParam(required = false) String chuDe) {
        if (phongCach == null || phongCach.isEmpty())
            return "{\"success\":false,\"message\":\"Chưa chọn phong cách!\"}";
        try {
            ThucDon td = thucDonService.getOrCreateThucDon();
            boolean ok = thucDonService.dangMon(td.getMaThucDon(), monAnId, phongCach, chuDe);
            return ok ? "{\"success\":true,\"message\":\"Đã đăng món lên thực đơn!\"}"
                      : "{\"success\":false,\"message\":\"Món này đã được đăng rồi!\"}";
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"success\":false,\"message\":\"Lỗi hệ thống!\"}";
        }
    }

    // ══════════════════════════════════════════
    //  PHONG CÁCH ẨM THỰC
    // ══════════════════════════════════════════
    @PostMapping(params = "action=thucdon-them-pc")
    @ResponseBody
    public String themPhongCach(@RequestParam String ten,
                                @RequestParam(required = false) String icon) {
        try {
            if (ten == null || ten.trim().isEmpty())
                return "{\"success\":false,\"message\":\"Tên phong cách không được trống!\"}";
            PhongCach pc = new PhongCach();
            pc.setTenPhongCach(ten.trim());
            pc.setIcon(icon != null && !icon.trim().isEmpty() ? icon.trim() : "🍽️");
            boolean ok = phongCachService.insert(pc);
            return ok
                ? "{\"success\":true,\"message\":\"Thêm phong cách thành công!\","
                    + "\"ma\":\"" + esc(pc.getMaPhongCach()) + "\","
                    + "\"ten\":\"" + esc(pc.getTenPhongCach()) + "\","
                    + "\"icon\":\"" + esc(pc.getIcon()) + "\"}"
                : "{\"success\":false,\"message\":\"Phong cách đã tồn tại hoặc lỗi hệ thống!\"}";
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"success\":false,\"message\":\"Lỗi hệ thống!\"}";
        }
    }

    @PostMapping(params = "action=thucdon-sua-pc")
    @ResponseBody
    public String suaPhongCach(@RequestParam int id,
                               @RequestParam String ten,
                               @RequestParam(required = false) String icon) {
        try {
            if (ten == null || ten.trim().isEmpty())
                return "{\"success\":false,\"message\":\"Tên không được trống!\"}";
            PhongCach pc = new PhongCach();
            pc.setPhongCachId(id);
            pc.setTenPhongCach(ten.trim());
            pc.setIcon(icon != null && !icon.trim().isEmpty() ? icon.trim() : "🍽️");
            boolean ok = phongCachService.update(pc);
            return ok
                ? "{\"success\":true,\"message\":\"Đã cập nhật phong cách!\","
                    + "\"ten\":\"" + esc(pc.getTenPhongCach()) + "\","
                    + "\"icon\":\"" + esc(pc.getIcon()) + "\"}"
                : "{\"success\":false,\"message\":\"Cập nhật thất bại!\"}";
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"success\":false,\"message\":\"Lỗi hệ thống!\"}";
        }
    }

    @GetMapping(params = "action=thucdon-xoa-pc")
    public String xoaPhongCach(@RequestParam int id, HttpSession session) {
        if (!hasAccess(session, "thucdon")) return "redirect:/login";
        try {
            boolean ok = phongCachService.delete(id);
            session.setAttribute("msg", ok
                ? "success:Đã xoá phong cách!"
                : "error:Không thể xoá (còn món đang đăng hoặc là phong cách mặc định)!");
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("msg", "error:Lỗi hệ thống!");
        }
        return "redirect:/admin?action=thucdon";
    }

    @GetMapping(params = "action=thucdon-an-pc")
    public String anPhongCach(@RequestParam int id, @RequestParam int tt, HttpSession session) {
        if (!hasAccess(session, "thucdon")) return "redirect:/login";
        try {
            boolean ok = phongCachService.doiTrangThai(id, tt);
            session.setAttribute("msg", ok
                ? "success:" + (tt == 1 ? "Đã hiện phong cách!" : "Đã ẩn phong cách!")
                : "error:Thao tác thất bại!");
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("msg", "error:Lỗi hệ thống!");
        }
        return "redirect:/admin?action=thucdon";
    }

    // ══════════════════════════════════════════
    //  QUẢN LÝ ĐƠN HÀNG
    // ══════════════════════════════════════════
    @GetMapping(params = "action=donhang")
    public String showDonHang(Model model, HttpSession session) {
        if (!hasAccess(session, "donhang")) return "redirect:/login";
        model.addAttribute("danhSachDonHang", donHangService.getAllDonHang());
        return "admin/donhang";
    }

    @GetMapping(params = "action=donhang-data")
    @ResponseBody
    public String getDonHangData(HttpSession session) {
        if (!hasAccess(session, "donhang")) return "[]";
        List<DonHang> list = donHangService.getAllDonHang();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            DonHang o = list.get(i);
            if (i > 0) sb.append(",");
            sb.append("{")
              .append("\"donHangId\":").append(o.getDonHangId()).append(",")
              .append("\"tenKhach\":\"").append(esc(o.getTenKhach())).append("\",")
              .append("\"sdt\":\"").append(esc(o.getSdt())).append("\",")
              .append("\"diaChi\":\"").append(esc(o.getDiaChi())).append("\",")
              .append("\"hinhThuc\":\"").append(esc(o.getHinhThuc())).append("\",")
              .append("\"ghiChu\":\"").append(esc(o.getGhiChu())).append("\",")
              .append("\"tongTien\":").append(o.getTongTien()).append(",")
              .append("\"trangThai\":").append(o.getTrangThai())
              .append("}");
        }
        return sb.append("]").toString();
    }

    @GetMapping(params = "action=donhang-chitiet")
    public String showDonHangChiTiet(@RequestParam int id,
                                     @RequestParam(required = false) String updateTT,
                                     Model model, HttpSession session) {
        if (!hasAccess(session, "donhang")) return "redirect:/login";
        try {
            if (updateTT != null && !updateTT.isEmpty()) {
                donHangService.updateTrangThai(id, Integer.parseInt(updateTT));
                return "redirect:/admin?action=donhang-chitiet&id=" + id;
            }
            DonHang dh = donHangService.getById(id);
            if (dh == null) return "redirect:/admin?action=donhang";
            model.addAttribute("donHang",    dh);
            model.addAttribute("chiTiet",    donHangService.getChiTietByDonHangId(id));
            model.addAttribute("currentPage", "donhang");
            model.addAttribute("pageTitle",   "Chi tiết đơn hàng #" + id);
            return "admin/donhang-chitiet";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/admin?action=donhang";
        }
    }

    @GetMapping(params = "action=donhang-chitiet-json")
    @ResponseBody
    public String getDonHangChiTietJson(@RequestParam int id) {
        try {
            List<DonHangChiTiet> list = donHangService.getChiTietByDonHangId(id);
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                DonHangChiTiet ct = list.get(i);
                if (i > 0) sb.append(",");
                sb.append("{")
                  .append("\"tenMon\":\"").append(esc(ct.getTenMon())).append("\",")
                  .append("\"hinhAnh\":\"").append(esc(ct.getHinhAnh())).append("\",")
                  .append("\"soLuong\":").append(ct.getSoLuong()).append(",")
                  .append("\"donGia\":").append(ct.getDonGia())
                  .append("}");
            }
            return sb.append("]").toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "[]";
        }
    }

    @PostMapping(params = "action=donhang-status")
    @ResponseBody
    public String updateDonHangStatus(@RequestParam int donHangId, @RequestParam int trangThai) {
        if (trangThai < 0 || trangThai > 4)
            return "{\"success\":false,\"message\":\"Trạng thái không hợp lệ\"}";
        try {
            boolean ok = donHangService.updateTrangThai(donHangId, trangThai);
            return ok ? "{\"success\":true}" : "{\"success\":false,\"message\":\"Cập nhật thất bại\"}";
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"success\":false,\"message\":\"Lỗi hệ thống\"}";
        }
    }

    @GetMapping(params = "action=donhang-chart-range")
    @ResponseBody
    public String getChartRange(@RequestParam(required = false) String from,
                                @RequestParam(required = false) String to) {
        if (from == null || to == null || from.isEmpty() || to.isEmpty())
            return "{\"labels\":[],\"values\":[]}";
        try {
            Map<String, Double> data = donHangService.getDoanhThuTheoKhoang(from, to);
            StringBuilder labels = new StringBuilder("[");
            StringBuilder values = new StringBuilder("[");
            boolean first = true;
            for (Map.Entry<String, Double> e : data.entrySet()) {
                if (!first) { labels.append(","); values.append(","); }
                labels.append("\"").append(e.getKey()).append("\"");
                values.append(e.getValue().longValue());
                first = false;
            }
            return "{\"labels\":" + labels.append("]") + ",\"values\":" + values.append("]") + "}";
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"labels\":[],\"values\":[]}";
        }
    }

    // ══════════════════════════════════════════
    //  QUẢN LÝ KHUYẾN MÃI
    // ══════════════════════════════════════════
    @GetMapping(params = "action=khuyenmai")
    public String showKhuyenMai(@RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String loaiGiam,
                                @RequestParam(required = false) String trangThai,
                                Model model, HttpSession session) {
        if (!hasAccess(session, "khuyenmai")) return "redirect:/login";
        try {
            model.addAttribute("danhSach",       khuyenMaiService.getAll(keyword, loaiGiam, trangThai));
            model.addAttribute("keyword",        keyword);
            model.addAttribute("loaiGiam",       loaiGiam);
            model.addAttribute("trangThai",      trangThai);
            model.addAttribute("demDangChay",    khuyenMaiService.demDangChay());
            model.addAttribute("tongTienDaGiam", khuyenMaiService.tongTienDaGiam());
            model.addAttribute("currentPage",    "khuyenmai");
            model.addAttribute("pageTitle",      "Quản lý Khuyến mãi");
            return "admin/khuyenmai";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/admin";
        }
    }

    @GetMapping(params = "action=khuyenmai-form")
    public String showKhuyenMaiForm(@RequestParam(required = false) String id,
                                    Model model, HttpSession session) {
        if (!hasAccess(session, "khuyenmai")) return "redirect:/login";
        try {
            if (id != null && !id.isEmpty()) {
                model.addAttribute("km",        khuyenMaiService.getById(Integer.parseInt(id)));
                model.addAttribute("pageTitle", "Chỉnh sửa Khuyến mãi");
            } else {
                model.addAttribute("pageTitle", "Thêm Khuyến mãi mới");
            }
            model.addAttribute("currentPage", "khuyenmai");
            return "admin/khuyenmai-form";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/admin?action=khuyenmai";
        }
    }

    @GetMapping(params = "action=khuyenmai-doi-trang-thai")
    public String doiTrangThaiKM(@RequestParam int id, @RequestParam String tt, HttpSession session) {
        if (!hasAccess(session, "khuyenmai")) return "redirect:/login";
        try { khuyenMaiService.doiTrangThai(id, tt); } catch (Exception e) { e.printStackTrace(); }
        return "redirect:/admin?action=khuyenmai&msg=ok";
    }

    @GetMapping(params = "action=khuyenmai-xoa")
    public String xoaKhuyenMai(@RequestParam int id, HttpSession session) {
        if (!hasAccess(session, "khuyenmai")) return "redirect:/login";
        try { khuyenMaiService.delete(id); } catch (Exception e) { e.printStackTrace(); }
        return "redirect:/admin?action=khuyenmai&msg=deleted";
    }

    @PostMapping(params = "action=khuyenmai-save")
    public String saveKhuyenMai(@RequestParam Map<String, String> params, HttpSession session) {
        if (!hasAccess(session, "khuyenmai")) return "redirect:/login";
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
            KhuyenMai km = new KhuyenMai();
            String idStr = params.get("id");
            if (idStr != null && !idStr.isEmpty()) km.setId(Integer.parseInt(idStr));
            km.setTenChienDich(params.get("tenChienDich"));
            km.setMaCode(params.get("maCode").toUpperCase().trim());
            km.setMoTa(params.get("moTa"));
            km.setLoaiGiam(params.get("loaiGiam"));
            km.setGiaTriGiam(new BigDecimal(params.get("giaTriGiam")));
            String giamToiDaStr = params.get("giamToiDa");
            km.setGiamToiDa((giamToiDaStr != null && !giamToiDaStr.isEmpty()) ? new BigDecimal(giamToiDaStr) : null);
            km.setDonHangToiThieu(new BigDecimal(params.get("donHangToiThieu")));
            String tongStr = params.get("tongLuotDung");
            km.setTongLuotDung((tongStr != null && !tongStr.isEmpty()) ? Integer.parseInt(tongStr) : null);
            km.setMoiUserMot("1".equals(params.get("moiUserMot")));
            km.setDoiTuong(params.get("doiTuong"));
            km.setNgayBatDau(new Timestamp(sdf.parse(params.get("ngayBatDau")).getTime()));
            km.setNgayKetThuc(new Timestamp(sdf.parse(params.get("ngayKetThuc")).getTime()));
            km.setTrangThai(params.get("trangThai"));
            if (km.getId() == 0) khuyenMaiService.insert(km);
            else                 khuyenMaiService.update(km);
            return "redirect:/admin?action=khuyenmai&msg=saved";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/admin?action=khuyenmai&msg=error";
        }
    }

    // ══════════════════════════════════════════
    //  QUẢN LÝ ĐÁNH GIÁ
    // ══════════════════════════════════════════
    @GetMapping(params = "action=danhgia")
    public String showDanhGia(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String soSao,
                              @RequestParam(required = false) String trangThai,
                              Model model, HttpSession session) {
        if (!hasAccess(session, "danhgia")) return "redirect:/login";
        String msg = (String) session.getAttribute("msg");
        if (msg != null) { model.addAttribute("msg", msg); session.removeAttribute("msg"); }
        model.addAttribute("danhSach",     danhGiaService.getAll(keyword, soSao, trangThai));
        model.addAttribute("tongDanhGia",  danhGiaService.demTong());
        model.addAttribute("chuaPhanHoi",  danhGiaService.demChuaPhanHoi());
        model.addAttribute("trungBinhSao", danhGiaService.trungBinhSao());
        model.addAttribute("keyword",      keyword);
        model.addAttribute("soSao",        soSao);
        model.addAttribute("trangThai",    trangThai);
        return "admin/danhgia";
    }

    @PostMapping(params = "action=danhgia-phanhoi")
    public String phanHoiDanhGia(@RequestParam int danhGiaId,
                                 @RequestParam String phanHoi,
                                 HttpSession session) {
        if (!hasAccess(session, "danhgia")) return "redirect:/login";
        try {
            boolean ok = danhGiaService.phanHoi(danhGiaId, phanHoi);
            session.setAttribute("msg", ok ? "success:Đã gửi phản hồi!" : "error:Phản hồi thất bại!");
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("msg", "error:Lỗi hệ thống!");
        }
        return "redirect:/admin?action=danhgia";
    }

    @GetMapping(params = "action=danhgia-an")
    public String anDanhGia(@RequestParam int id, HttpSession session) {
        if (!hasAccess(session, "danhgia")) return "redirect:/login";
        return doiTrangThaiDG(id, 0, session);
    }

    @GetMapping(params = "action=danhgia-hien")
    public String hienDanhGia(@RequestParam int id, HttpSession session) {
        if (!hasAccess(session, "danhgia")) return "redirect:/login";
        return doiTrangThaiDG(id, 1, session);
    }

    private String doiTrangThaiDG(int id, int tt, HttpSession session) {
        try {
            danhGiaService.doiTrangThai(id, tt);
            session.setAttribute("msg", "success:" + (tt == 1 ? "Đã hiện đánh giá!" : "Đã ẩn đánh giá!"));
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("msg", "error:Thao tác thất bại!");
        }
        return "redirect:/admin?action=danhgia";
    }

    @GetMapping(params = "action=danhgia-xoa")
    public String xoaDanhGia(@RequestParam int id, HttpSession session) {
        if (!hasAccess(session, "danhgia")) return "redirect:/login";
        try {
            boolean ok = danhGiaService.delete(id);
            session.setAttribute("msg", ok ? "success:Đã xoá đánh giá!" : "error:Xoá thất bại!");
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("msg", "error:Lỗi hệ thống!");
        }
        return "redirect:/admin?action=danhgia";
    }

    // ══════════════════════════════════════════
    //  QUẢN LÝ TIN NHẮN
    // ══════════════════════════════════════════
    @GetMapping(params = "action=tinnhan")
    public String showTinNhan(
            @RequestParam(required = false) String kn_id,
            @RequestParam(required = false) String kn_ten,
            @RequestParam(required = false) String kn_don,
            Model model, HttpSession session) {
        if (!hasAccess(session, "tinnhan")) return "redirect:/login";
        model.addAttribute("tongChuaDoc", tinNhanService.demChuaDoc());
        model.addAttribute("currentPage", "tinnhan");
        model.addAttribute("pageTitle",   "Tin nhắn");
        model.addAttribute("autoOpenKhachId",  kn_id);
        model.addAttribute("autoOpenKhachTen", kn_ten);
        model.addAttribute("autoOpenDon",      kn_don);
        return "admin/tinnhan";
    }

    // ══════════════════════════════════════════
    //  QUẢN LÝ KHÁCH HÀNG
    // ══════════════════════════════════════════
    @GetMapping(params = "action=khachhang")
    public String showKhachHang(@RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String hang,
                                @RequestParam(required = false) String trangThai,
                                Model model, HttpSession session) {
        if (!hasAccess(session, "khachhang")) return "redirect:/login";
        model.addAttribute("danhSach",       khachHangService.getDanhSach(keyword, hang, trangThai));
        model.addAttribute("tongKhachHang",  khachHangService.demTong());
        model.addAttribute("khachMoiThang",  khachHangService.demKhachMoiThang());
        model.addAttribute("khachVip",       khachHangService.demKhachVip());
        model.addAttribute("keyword",        keyword);
        model.addAttribute("hang",           hang);
        model.addAttribute("trangThai",      trangThai);
        model.addAttribute("currentPage",    "khachhang");
        model.addAttribute("pageTitle",      "Quản lý Khách hàng");
     // Thêm dòng này vào showKhachHang, trước dòng return
        List<List<String>> avatarColors = List.of(
        	    List.of("#FDECEA", "#E53935"),
        	    List.of("#E8F5E9", "#43A047"),
        	    List.of("#E3F2FD", "#1E88E5"),
        	    List.of("#FFF3E0", "#FB8C00"),
        	    List.of("#F3E5F5", "#8E24AA"),
        	    List.of("#E0F7FA", "#00ACC1"),
        	    List.of("#FCE4EC", "#D81B60"),
        	    List.of("#F9FBE7", "#C0CA33")
        );
        model.addAttribute("avatarColors", avatarColors);
        return "admin/khachhang";
        
    }

    @GetMapping(params = "action=khachhang-lock")
    public String lockKhachHang(@RequestParam int id,
                                @RequestParam String tt,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String hang,
                                @RequestParam(required = false) String trangThai,
                                HttpSession session) {
        if (!hasAccess(session, "khachhang")) return "redirect:/login";
        try {
            khachHangService.doiTrangThai(id, tt);
            session.setAttribute("toastKH", "locked".equals(tt)
                ? "error:Đã khóa tài khoản!" : "success:Đã mở khóa tài khoản!");
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("toastKH", "error:Thao tác thất bại!");
        }
        String redirect = "/admin?action=khachhang";
        if (keyword   != null) redirect += "&keyword="   + keyword;
        if (hang      != null) redirect += "&hang="      + hang;
        if (trangThai != null) redirect += "&trangThai=" + trangThai;
        return "redirect:" + redirect;
    }

    // ══════════════════════════════════════════
    //  QUẢN LÝ DANH MỤC
    // ══════════════════════════════════════════
    @GetMapping(params = "action=danhmuc")
    public String showDanhMuc(@RequestParam(required = false) String keyword,
                              @RequestParam(defaultValue = "1") int page,
                              Model model, HttpSession session) {
        if (!hasAccess(session, "danhmuc")) return "redirect:/login";
        String msg = (String) session.getAttribute("msg");
        if (msg != null) { model.addAttribute("msg", msg); session.removeAttribute("msg"); }

        List<DanhMuc> danhSach = danhMucService.getAll();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            danhSach = danhSach.stream()
                .filter(dm -> dm.getTenDanhMuc().toLowerCase().contains(kw))
                .collect(java.util.stream.Collectors.toList());
        }

        int pageSize  = 10;
        int total     = danhSach.size();
        int totalPage = (int) Math.ceil((double) total / pageSize);
        if (page < 1) page = 1;
        if (totalPage > 0 && page > totalPage) page = totalPage;
        int fromIdx = (page - 1) * pageSize;
        int toIdx   = Math.min(fromIdx + pageSize, total);

        model.addAttribute("danhSach",   total > 0 ? danhSach.subList(fromIdx, toIdx) : danhSach);
        model.addAttribute("total",      total);
        model.addAttribute("page",       page);
        model.addAttribute("totalPage",  totalPage);
        model.addAttribute("pageSize",   pageSize);
        model.addAttribute("keyword",    keyword);
        model.addAttribute("currentPage","danhmuc");
        model.addAttribute("pageTitle",  "Quản lý Danh mục");
        return "admin/danhmuc";
    }

    @GetMapping(params = "action=danhmuc-them")
    public String showFormThemDM(Model model, HttpSession session) {
        if (!hasAccess(session, "danhmuc")) return "redirect:/login";
        model.addAttribute("currentPage", "danhmuc");
        model.addAttribute("pageTitle",   "Thêm danh mục mới");
        return "admin/danhmuc-form";
    }

    @GetMapping(params = "action=danhmuc-sua")
    public String showFormSuaDM(@RequestParam int id, Model model, HttpSession session) {
        if (!hasAccess(session, "danhmuc")) return "redirect:/login";
        DanhMuc dm = danhMucService.getById(id);
        if (dm == null) return "redirect:/admin?action=danhmuc";
        model.addAttribute("dm",          dm);
        model.addAttribute("currentPage", "danhmuc");
        model.addAttribute("pageTitle",   "Sửa danh mục");
        return "admin/danhmuc-form";
    }

    @PostMapping(params = "action=danhmuc-them")
    public String themDanhMuc(@RequestParam Map<String, String> params,
                              @RequestParam(value = "hinhAnh", required = false) MultipartFile hinhAnhFile,
                              HttpSession session) {
        if (!hasAccess(session, "danhmuc")) return "redirect:/login";
        DanhMuc dm = buildDanhMucFromParams(params);
        String hinhAnh = uploadAnh(hinhAnhFile, null);
        if (hinhAnh == null || hinhAnh.isEmpty()) {
            hinhAnh = params.getOrDefault("hinhAnhEmoji", "🍽️");
        }
        dm.setHinhAnh(hinhAnh);
        boolean ok = danhMucService.insert(dm);
        session.setAttribute("msg", ok ? "success:Thêm danh mục thành công!" : "error:Thêm danh mục thất bại!");
        return "redirect:/admin?action=danhmuc";
    }

    @PostMapping(params = "action=danhmuc-sua")
    public String suaDanhMuc(@RequestParam Map<String, String> params,
                             @RequestParam(value = "hinhAnh", required = false) MultipartFile hinhAnhFile,
                             HttpSession session) {
        if (!hasAccess(session, "danhmuc")) return "redirect:/login";
        DanhMuc dm = buildDanhMucFromParams(params);
        dm.setDanhMucId(Integer.parseInt(params.get("danhMucId")));
        String hinhAnh = uploadAnh(hinhAnhFile, params.get("hinhAnhCu"));
        if (hinhAnh == null || hinhAnh.isEmpty()) {
            hinhAnh = params.getOrDefault("hinhAnhEmoji", "🍽️");
        }
        dm.setHinhAnh(hinhAnh);
        boolean ok = danhMucService.update(dm);
        session.setAttribute("msg", ok ? "success:Cập nhật danh mục thành công!" : "error:Cập nhật danh mục thất bại!");
        return "redirect:/admin?action=danhmuc";
    }

    @GetMapping(params = "action=danhmuc-xoa")
    public String xoaDanhMuc(@RequestParam int id, HttpSession session) {
        if (!hasAccess(session, "danhmuc")) return "redirect:/login";
        boolean ok = danhMucService.delete(id);
        session.setAttribute("msg", ok ? "success:Xóa danh mục thành công!" : "error:Xóa danh mục thất bại!");
        return "redirect:/admin?action=danhmuc";
    }

    @GetMapping(params = "action=danhmuc-doi-tt")
    public String doiTrangThaiDM(@RequestParam int id, @RequestParam int tt, HttpSession session) {
        if (!hasAccess(session, "hangtv")) return "redirect:/login";
        boolean ok = danhMucService.doiTrangThai(id, tt);
        session.setAttribute("msg", ok
            ? "success:" + (tt == 1 ? "Đã hiển thị danh mục!" : "Đã ẩn danh mục!")
            : "error:Thao tác thất bại!");
        return "redirect:/admin?action=danhmuc";
    }

    // ══════════════════════════════════════════
    //  QUẢN LÝ HẠNG THÀNH VIÊN
    // ══════════════════════════════════════════
    @GetMapping(params = "action=hangtv")
    public String hienThiDanhSachHang(Model model, HttpSession session) {
        if (!hasAccess(session, "hangtv")) return "redirect:/login";
        String successMsg = (String) session.getAttribute("successMsg");
        String errorMsg   = (String) session.getAttribute("errorMsg");
        if (successMsg != null) { model.addAttribute("successMsg", successMsg); session.removeAttribute("successMsg"); }
        if (errorMsg   != null) { model.addAttribute("errorMsg",   errorMsg);   session.removeAttribute("errorMsg"); }
        model.addAttribute("listHang",    hangThanhVienService.getAllSimple());
        model.addAttribute("tongHang",    hangThanhVienService.demTongHang());
        model.addAttribute("tongKhach",   hangThanhVienService.demTongKhachTheoHang());
        model.addAttribute("pageTitle",   "Quản lý hạng thành viên");
        model.addAttribute("currentPage", "hangtv");
        return "admin/hangtv";
    }

    @PostMapping(params = {"action=hangtv", "subAction=them"})
    public String themHang(@RequestParam Map<String, String> params,
                           @RequestParam(value = "quyenLoi", required = false) String[] quyenLoi,
                           HttpSession session) {
        if (!hasAccess(session, "hangtv")) return "redirect:/login";
        HangThanhVien h = buildHangFromParams(params, quyenLoi);
        boolean ok = hangThanhVienService.insert(h);
        session.setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Thêm hạng thành công!" : "Thêm hạng thất bại!");
        return "redirect:/admin?action=hangtv";
    }

    @PostMapping(params = {"action=hangtv", "subAction=sua"})
    public String suaHang(@RequestParam Map<String, String> params,
                          @RequestParam(value = "quyenLoi", required = false) String[] quyenLoi,
                          HttpSession session) {
        if (!hasAccess(session, "hangtv")) return "redirect:/login";
        HangThanhVien h = buildHangFromParams(params, quyenLoi);
        h.setHangId(Integer.parseInt(params.get("hangId")));
        boolean ok = hangThanhVienService.update(h);
        session.setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Cập nhật hạng thành công!" : "Cập nhật thất bại!");
        return "redirect:/admin?action=hangtv";
    }

    @PostMapping(params = {"action=hangtv", "subAction=xoa"})
    public String xoaHang(@RequestParam int hangId, HttpSession session) {
        if (!hasAccess(session, "khieunai")) return "redirect:/login";
        boolean ok = hangThanhVienService.delete(hangId);
        session.setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Đã xóa hạng!" : "Không thể xóa hạng mặc định!");
        return "redirect:/admin?action=hangtv";
    }

    // ══════════════════════════════════════════
    //  QUẢN LÝ KHIẾU NẠI
    // ══════════════════════════════════════════
    @GetMapping(params = "action=khieunai")
    public String showKhieuNai(@RequestParam(required = false) String trangThai,
                               @RequestParam(required = false) String loaiVanDe,
                               @RequestParam(required = false) String tuNgay,
                               @RequestParam(required = false) String denNgay,
                               @RequestParam(required = false) String tuKhoa,
                               @RequestParam(defaultValue = "1") int page,
                               Model model, HttpSession session) {
        if (!hasAccess(session, "khieunai")) return "redirect:/login";
        try {
            if (trangThai != null && trangThai.isEmpty()) trangThai = null;
            if (loaiVanDe != null && loaiVanDe.isEmpty()) loaiVanDe = null;
            if (tuKhoa    != null && tuKhoa.isEmpty())    tuKhoa    = null;

            int pageSize   = 10;
            List<KhieuNai> list = khieuNaiService.getAll(loaiVanDe, trangThai, tuNgay, denNgay, tuKhoa, page, pageSize);
            int totalItems = khieuNaiService.countAll(loaiVanDe, trangThai, tuNgay, denNgay, tuKhoa);
            int totalPages = (int) Math.ceil((double) totalItems / pageSize);

            model.addAttribute("listKhieuNai",    list);
            model.addAttribute("pageNum",         page);
            model.addAttribute("totalPages",      totalPages);
            model.addAttribute("totalItems",      totalItems);
            model.addAttribute("pageSize",        pageSize);
            model.addAttribute("trangThaiFilter", trangThai  != null ? trangThai  : "");
            model.addAttribute("loaiVanDeFilter", loaiVanDe  != null ? loaiVanDe  : "");
            model.addAttribute("tuNgayFilter",    tuNgay     != null ? tuNgay     : "");
            model.addAttribute("denNgayFilter",   denNgay    != null ? denNgay    : "");
            model.addAttribute("tuKhoaFilter",    tuKhoa     != null ? tuKhoa     : "");
            model.addAttribute("tongTatCa",   khieuNaiService.countTatCa());
            model.addAttribute("chuaXuLy",    khieuNaiService.countByTrangThai("Chưa xử lý"));
            model.addAttribute("dangXuLy",    khieuNaiService.countByTrangThai("Đang xử lý"));
            model.addAttribute("daGiaiQuyet", khieuNaiService.countByTrangThai("Đã giải quyết"));
            model.addAttribute("tuChoiXuLy",  khieuNaiService.countByTrangThai("Từ chối xử lý"));
            model.addAttribute("pageTitle",   "Quản lý Khiếu nại");
            model.addAttribute("activeMenu",  "khieunai");
            return "admin/khieunai";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/admin";
        }
    }

    @GetMapping(params = "action=khieunai-xuly")
    public String xuLyKhieuNai(@RequestParam int khieuNaiId,
                               @RequestParam String trangThai,
                               HttpSession session) {
        if (!hasAccess(session, "khieunai")) return "redirect:/login";
        try { khieuNaiService.updateTrangThai(khieuNaiId, trangThai); } catch (Exception e) { e.printStackTrace(); }
        return "redirect:/admin?action=khieunai";
    }

    @PostMapping(params = "action=khieunai-phanhoi")
    public String phanHoiKhieuNai(@RequestParam int khieuNaiId,
                                  @RequestParam(required = false) String phanHoi,
                                  HttpSession session) {
        if (!hasAccess(session, "khieunai")) return "redirect:/login";
        try {
            if (phanHoi != null && !phanHoi.trim().isEmpty())
                khieuNaiService.savePhanHoi(khieuNaiId, phanHoi.trim());
            else
                khieuNaiService.updateTrangThai(khieuNaiId, "Đã giải quyết");
        } catch (Exception e) { e.printStackTrace(); }
        return "redirect:/admin?action=khieunai";
    }

    @PostMapping(params = "action=khieunai-tuchoi")
    public String tuChoiKhieuNai(@RequestParam int khieuNaiId,
                                 @RequestParam(required = false) String lyDoTuChoi,
                                 HttpSession session) {
        if (!hasAccess(session, "khieunai")) return "redirect:/login";
        try {
            String lyDo = (lyDoTuChoi == null || lyDoTuChoi.trim().isEmpty())
                ? "Không có lý do cụ thể." : lyDoTuChoi.trim();
            khieuNaiService.savePhanHoiTuChoi(khieuNaiId, lyDo);
        } catch (Exception e) { e.printStackTrace(); }
        return "redirect:/admin?action=khieunai";
    }

    @PostMapping(params = "action=khieunai-xuly-ajax")
    @ResponseBody
    public String xuLyKhieuNaiAjax(@RequestParam int khieuNaiId,
                                   @RequestParam(required = false) String trangThai,
                                   @RequestParam(required = false) String phuongThuc) {
        try {
            if (phuongThuc != null && !phuongThuc.trim().isEmpty())
                khieuNaiService.savePhanHoi(khieuNaiId, phuongThuc.trim());
            else
                khieuNaiService.updateTrangThai(khieuNaiId, trangThai);
            return "{\"success\":true}";
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"success\":false,\"message\":\"" + esc(e.getMessage()) + "\"}";
        }
    }

    // ══════════════════════════════════════════
    //  QUẢN LÝ NHÂN VIÊN
    // ══════════════════════════════════════════

    // ── Danh sách nhân viên ────────────────────────────────────────────────
    @GetMapping(params = "action=nhanvien")
    public String showNhanVien(Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        String msg = (String) session.getAttribute("msg");
        if (msg != null) { model.addAttribute("msg", msg); session.removeAttribute("msg"); }
        model.addAttribute("danhSach", nhanVienService.getAll());
        model.addAttribute("allPages", ALL_PAGES);
        model.addAttribute("pageTitle", "Quản lý Nhân viên");
        model.addAttribute("currentPage", "nhanvien");
        return "admin/nhanvien";
    }

    // ── Form tạo mới ───────────────────────────────────────────────────────
    @GetMapping(params = "action=nhanvien-them")
    public String showThemNhanVien(Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("allPages", ALL_PAGES);
        model.addAttribute("pageTitle", "Thêm Nhân viên");
        model.addAttribute("currentPage", "nhanvien");
        return "admin/nhanvien-form";
    }

    @PostMapping(params = "action=nhanvien-them")
    public String doThemNhanVien(
            @RequestParam String hoTen,
            @RequestParam String email,
            @RequestParam String matKhau,
            @RequestParam(value = "quyen", required = false) List<String> quyen,
            HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        String err = nhanVienService.taoTaiKhoan(hoTen, email, matKhau,
                         quyen != null ? quyen : List.of());
        if (err != null) { session.setAttribute("msg", "❌ " + err); }
        else             { session.setAttribute("msg", "✅ Tạo tài khoản thành công!"); }
        return "redirect:/admin?action=nhanvien";
    }

    // ── Form sửa ──────────────────────────────────────────────────────────
    @GetMapping(params = "action=nhanvien-sua")
    public String showSuaNhanVien(@RequestParam int id, Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        NhanVien nv = nhanVienService.getById(id);
        if (nv == null) return "redirect:/admin?action=nhanvien";
        model.addAttribute("nv", nv);
        model.addAttribute("allPages", ALL_PAGES);
        model.addAttribute("pageTitle", "Chỉnh sửa Nhân viên");
        model.addAttribute("currentPage", "nhanvien");
        return "admin/nhanvien-form";
    }

    @PostMapping(params = "action=nhanvien-sua")
    public String doSuaNhanVien(
            @RequestParam int id,
            @RequestParam String hoTen,
            @RequestParam String email,
            @RequestParam(defaultValue = "1") int trangThai,
            @RequestParam(value = "quyen", required = false) List<String> quyen,
            HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        String err = nhanVienService.capNhat(id, hoTen, email, trangThai,
                         quyen != null ? quyen : List.of());
        session.setAttribute("msg", err != null ? "❌ " + err : "✅ Cập nhật thành công!");
        return "redirect:/admin?action=nhanvien";
    }

    // ── Đổi mật khẩu (Ajax) ───────────────────────────────────────────────
    @PostMapping(params = "action=nhanvien-doi-mk")
    @ResponseBody
    public String doiMatKhau(@RequestParam int id,
                             @RequestParam String matKhauMoi,
                             HttpSession session) {
        if (!isAdmin(session)) return "{\"success\":false}";
        String err = nhanVienService.doiMatKhau(id, matKhauMoi);
        return err == null ? "{\"success\":true}" : "{\"success\":false,\"msg\":\"" + err + "\"}";
    }

    // ── Khoá / Mở khoá ────────────────────────────────────────────────────
    @GetMapping(params = "action=nhanvien-khoa")
    public String khoaNhanVien(@RequestParam int id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        nhanVienService.khoaTaiKhoan(id);
        session.setAttribute("msg", "🔒 Đã khoá tài khoản nhân viên.");
        return "redirect:/admin?action=nhanvien";
    }

    @GetMapping(params = "action=nhanvien-mo")
    public String moKhoaNhanVien(@RequestParam int id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        nhanVienService.moKhoaTaiKhoan(id);
        session.setAttribute("msg", "🔓 Đã mở khoá tài khoản nhân viên.");
        return "redirect:/admin?action=nhanvien";
    }

    // ── Xoá ───────────────────────────────────────────────────────────────
    @GetMapping(params = "action=nhanvien-xoa")
    public String xoaNhanVien(@RequestParam int id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        nhanVienService.xoa(id);
        session.setAttribute("msg", "🗑️ Đã xoá nhân viên.");
        return "redirect:/admin?action=nhanvien";
    }

    // ══════════════════════════════════════════
    //  HELPER METHODS
    // ══════════════════════════════════════════

    /** Upload ảnh — dùng MultipartFile thay vì Part */
    private String uploadAnh(MultipartFile file, String hinhAnhCu) {
        if (file == null || file.isEmpty()) return hinhAnhCu != null ? hinhAnhCu : "";
        try {
            String originalName = file.getOriginalFilename();
            if (originalName == null || originalName.isEmpty()) return hinhAnhCu != null ? hinhAnhCu : "";
            String ext         = originalName.substring(originalName.lastIndexOf("."));
            String newFileName = originalName.replace(ext, "") + "_" + System.currentTimeMillis() + ext;
            newFileName        = newFileName.replaceAll("\\s+", "_");
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);
            Path savedPath = dir.resolve(newFileName);
            Files.copy(file.getInputStream(), savedPath, StandardCopyOption.REPLACE_EXISTING);
            
            System.out.println("=== FILE SAVED TO: " + savedPath.toAbsolutePath());
            return "/assets/images/" + newFileName;
            
        } catch (Exception e) {
            e.printStackTrace();
            return hinhAnhCu != null ? hinhAnhCu : "";
        }
    }

    private MonAn buildMonAnFromParams(Map<String, String> params) {
        MonAn m = new MonAn();
        m.setTenMon(params.get("tenMon"));
        m.setMoTa(params.get("moTa"));
        m.setDonGia(Double.parseDouble(params.get("donGia")));
        m.setLoaiMonId(Integer.parseInt(params.get("loaiMonId")));
        m.setActive("1".equals(params.get("isActive")));
        return m;
    }

    private DanhMuc buildDanhMucFromParams(Map<String, String> params) {
        DanhMuc dm = new DanhMuc();
        dm.setTenDanhMuc(params.get("tenDanhMuc"));
        dm.setMoTa(params.get("moTa"));
        String thuTuStr = params.get("thuTu");
        dm.setThuTu(thuTuStr != null && !thuTuStr.isEmpty() ? Integer.parseInt(thuTuStr) : 0);
        String ttStr = params.get("trangThai");
        dm.setTrangThai(ttStr != null ? Integer.parseInt(ttStr) : 1);
        return dm;
    }

    private HangThanhVien buildHangFromParams(Map<String, String> params, String[] quyenLoi) {
        HangThanhVien h = new HangThanhVien();
        h.setTenHang(params.get("tenHang"));
        h.setIcon(params.getOrDefault("icon", "🥉"));
        h.setMoTa(params.get("moTa"));
        String chi = params.get("dieuKienChi");
        h.setDieuKienChi(chi != null && !chi.isEmpty() ? Double.parseDouble(chi) : 0);
        String don = params.get("dieuKienDon");
        h.setDieuKienDon(don != null && !don.isEmpty() ? Integer.parseInt(don) : 0);
        h.setQuyenLoi(HangThanhVien.toJsonArray(quyenLoi));
        h.setLaMacDinh("1".equals(params.get("laMacDinh")));
        h.setTrangThai("active");
        String thuTu = params.get("thuTu");
        h.setThuTu(thuTu != null && !thuTu.isEmpty() ? Integer.parseInt(thuTu) : 1);
        return h;
    }


    private java.util.List<String> buildChartLabels(Map<String, Double> data) {
        return new java.util.ArrayList<>(data.keySet());
    }

    private java.util.List<Long> buildChartData(Map<String, Double> data) {
        java.util.List<Long> list = new java.util.ArrayList<>();
        data.values().forEach(v -> list.add(v.longValue()));
        return list;
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }
}
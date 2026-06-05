package com.savora.datdoan.controller;

import com.savora.datdoan.entity.*;
import com.savora.datdoan.security.CustomUserDetails;
import com.savora.datdoan.service.*;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.nio.file.*;
import java.nio.file.StandardCopyOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/nv")
public class NhanVienController {

    // ── Inject services ──────────────────────────────────────────────────────
    @Value("${upload.dir:src/main/resources/static/assets/images}")
    private String uploadDir;
    @Autowired private DonHangService         donHangService;
    @Autowired private AdminMonAnService      adminMonAnService;
    @Autowired private DanhMucService         danhMucService;
    @Autowired private ThucDonService         thucDonService;
    @Autowired private PhongCachService       phongCachService;
    @Autowired private DanhGiaService         danhGiaService;
    @Autowired private TinNhanService         tinNhanService;
    @Autowired private KhieuNaiService        khieuNaiService;
    @Autowired private KhuyenMaiService       khuyenMaiService;
    @Autowired private KhachHangService       khachHangService;
    @Autowired private HangThanhVienService   hangThanhVienService;

    // ══════════════════════════════════════════
    //  TRANG CHỦ — redirect sang trang đầu tiên có quyền
    // ══════════════════════════════════════════
    @GetMapping
    public String index(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        if (user == null) return "redirect:/login";
        if (user.getNhanVien() == null) return "redirect:/login";

        if (user.hasQuyen("donhang"))   return "redirect:/nv?action=donhang";
        if (user.hasQuyen("monan"))     return "redirect:/nv?action=monan";
        if (user.hasQuyen("danhmuc"))   return "redirect:/nv?action=danhmuc";
        if (user.hasQuyen("thucdon"))   return "redirect:/nv?action=thucdon";
        if (user.hasQuyen("danhgia"))   return "redirect:/nv?action=danhgia";
        if (user.hasQuyen("tinnhan"))   return "redirect:/nv?action=tinnhan";
        if (user.hasQuyen("khieunai"))  return "redirect:/nv?action=khieunai";
        if (user.hasQuyen("khuyenmai")) return "redirect:/nv?action=khuyenmai";
        if (user.hasQuyen("khachhang")) return "redirect:/nv?action=khachhang";
        if (user.hasQuyen("hangtv"))    return "redirect:/nv?action=hangtv";

        addCommonAttributes(model, user, null, "");
        return "nv/chua-cap-quyen";
    }

    // ══════════════════════════════════════════
    //  1. ĐƠN HÀNG
    // ══════════════════════════════════════════
    @GetMapping(params = "action=donhang")
    public String showDonHang(@AuthenticationPrincipal CustomUserDetails user,
                              Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "donhang");
        if (!hasQuyen(user, "donhang")) return "nv/chua-cap-quyen";
        try {
            model.addAttribute("danhSachDonHang", donHangService.getAllDonHang());
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/donhang";
    }

    // ── API: Lấy danh sách đơn hàng dạng JSON ───────────────────────────────
    @GetMapping(params = "action=donhang-data")
    @ResponseBody
    public Object getDonHangData(@AuthenticationPrincipal CustomUserDetails user) {
        if (!hasQuyen(user, "donhang")) return java.util.Collections.emptyList();
        try {
            return donHangService.getAllDonHang();
        } catch (Exception e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        }
    }

    // ── API: Chi tiết món trong đơn dạng JSON ───────────────────────────────
    @GetMapping(params = "action=donhang-chitiet-json")
    @ResponseBody
    public Object getChiTietDonHang(@AuthenticationPrincipal CustomUserDetails user,
                                    @RequestParam int id) {
        if (!hasQuyen(user, "donhang")) return java.util.Collections.emptyList();
        try {
            return donHangService.getChiTietByDonHangId(id);
        } catch (Exception e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        }
    }

    // ── API: Cập nhật trạng thái đơn hàng ───────────────────────────────────
    @PostMapping(params = "action=donhang-status")
    @ResponseBody
    public String updateTrangThai(@AuthenticationPrincipal CustomUserDetails user,
                                  @RequestParam int donHangId,
                                  @RequestParam int trangThai) {
        if (!hasQuyen(user, "donhang")) return "{\"success\":false,\"message\":\"Không có quyền\"}";
        try {
            boolean ok = donHangService.updateTrangThai(donHangId, trangThai);
            return ok ? "{\"success\":true}" : "{\"success\":false,\"message\":\"Cập nhật thất bại\"}";
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"success\":false,\"message\":\"Lỗi hệ thống\"}";
        }
    }

    // ══════════════════════════════════════════
    //  2. MÓN ĂN
    // ══════════════════════════════════════════
    @GetMapping(params = "action=monan")
    public String showMonAn(@AuthenticationPrincipal CustomUserDetails user,
                            Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "monan");
        if (!hasQuyen(user, "monan")) return "nv/chua-cap-quyen";
        try {
            model.addAttribute("danhSach", adminMonAnService.getAllMonAn());
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/monan";
    }

    // ── Thêm món ăn (GET form) ────────────────────────────────────────────────
    @GetMapping(params = "action=monan-them")
    public String showThemMonAn(@AuthenticationPrincipal CustomUserDetails user,
                                Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "monan");
        if (!hasQuyen(user, "monan")) return "nv/chua-cap-quyen";
        try {
            model.addAttribute("listDanhMuc", danhMucService.getAll());
            model.addAttribute("pageTitle", "Thêm món ăn mới");
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/monan-form";
    }

    // ── Sửa món ăn (GET form) ────────────────────────────────────────────────
    @GetMapping(params = "action=monan-sua")
    public String showSuaMonAn(@AuthenticationPrincipal CustomUserDetails user,
                               @RequestParam Integer id,
                               Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "monan");
        if (!hasQuyen(user, "monan")) return "nv/chua-cap-quyen";
        try {
            model.addAttribute("mon", adminMonAnService.getById(id));
            model.addAttribute("listDanhMuc", danhMucService.getAll());
            model.addAttribute("pageTitle", "Sửa món ăn");
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/monan-form";
    }

    // ── Xóa món ăn (GET action) ──────────────────────────────────────────────
    @GetMapping(params = "action=monan-xoa")
    public String xoaMonAn(@AuthenticationPrincipal CustomUserDetails user,
                           @RequestParam Integer id,
                           HttpSession session) {
        if (!hasQuyen(user, "monan")) return "nv/chua-cap-quyen";
        try {
            adminMonAnService.delete(id);
            session.setAttribute("msg", "Xóa món ăn thành công!");
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "Xóa thất bại: " + e.getMessage());
        }
        return "redirect:/nv?action=monan";
    }

    // ══════════════════════════════════════════
    //  3. DANH MỤC
    // ══════════════════════════════════════════
    @GetMapping(params = "action=danhmuc")
    public String showDanhMuc(@AuthenticationPrincipal CustomUserDetails user,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(defaultValue = "1") int page,
                              Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "danhmuc");
        if (!hasQuyen(user, "danhmuc")) return "nv/chua-cap-quyen";
        try {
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
            model.addAttribute("pageTitle",  "Quản lý Danh mục");
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/danhmuc";
    }

    // ══════════════════════════════════════════
    //  4. THỰC ĐƠN
    // ══════════════════════════════════════════
    @GetMapping(params = "action=thucdon")
    public String showThucDon(@AuthenticationPrincipal CustomUserDetails user,
                              @RequestParam(required = false) String phongCach,
                              Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "thucdon");
        if (!hasQuyen(user, "thucdon")) return "nv/chua-cap-quyen";
        try {
            ThucDon td = thucDonService.getOrCreateThucDon();
            List<PhongCach> danhSachPC = phongCachService.getAll();
            if (phongCach == null || phongCach.isEmpty())
                phongCach = danhSachPC.isEmpty() ? "Asia" : danhSachPC.get(0).getMaPhongCach();

            List<MonAn> danhSachMon = thucDonService.getAllMonAnVoiTrangThai(td.getMaThucDon(), phongCach);
            long soMonHienTai = danhSachMon.stream().filter(MonAn::isDaDang).count();
            Map<String, Integer> thongKe = thucDonService.thongKeTheoPhongCach(td.getMaThucDon());

            Map<String, Integer> soMonMap = new java.util.LinkedHashMap<>();
            for (PhongCach pc : danhSachPC) {
                soMonMap.put(pc.getMaPhongCach(), thongKe.getOrDefault(pc.getMaPhongCach(), 0));
            }

            List<String> danhSachEmoji = java.util.Arrays.asList(
                "🍜","🍣","🍕","🍔","🌮","🍱","🥗","🍛","🍝","🥘",
                "🍲","🥩","🍗","🍖","🦞","🦐","🐟","🥦","🍱","☕",
                "🍵","🥂","🍷","🍹","🧁","🍰","🎂","🍡","🌏","🌍"
            );

            Map<String, String> pcLabelMap = new java.util.LinkedHashMap<>();
            for (PhongCach pc : danhSachPC) {
                pcLabelMap.put(pc.getMaPhongCach(), pc.getIcon() + " " + pc.getTenPhongCach());
            }

            model.addAttribute("thucDon",          td);
            model.addAttribute("phongCach",        phongCach);
            model.addAttribute("danhSachPC",       danhSachPC);
            model.addAttribute("phongCachList",    danhSachPC);
            model.addAttribute("danhSachMon",      danhSachMon);
            model.addAttribute("soMonHienTai",     soMonHienTai);
            model.addAttribute("soMonMap",         soMonMap);
            model.addAttribute("thongKePhongCach", thongKe);
            model.addAttribute("danhSachEmoji",    danhSachEmoji);
            model.addAttribute("pcLabelMap",       pcLabelMap);
            model.addAttribute("pageTitle",        "Quản lý Thực đơn");
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/thucdon";
    }

    // ══════════════════════════════════════════
    //  5. ĐÁNH GIÁ
    // ══════════════════════════════════════════
    @GetMapping(params = "action=danhgia")
    public String showDanhGia(@AuthenticationPrincipal CustomUserDetails user,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String soSao,
                              @RequestParam(required = false) String trangThai,
                              Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "danhgia");
        if (!hasQuyen(user, "danhgia")) return "nv/chua-cap-quyen";
        try {
            model.addAttribute("danhSach",     danhGiaService.getAll(keyword, soSao, trangThai));
            model.addAttribute("tongDanhGia",  danhGiaService.demTong());
            model.addAttribute("chuaPhanHoi",  danhGiaService.demChuaPhanHoi());
            model.addAttribute("trungBinhSao", danhGiaService.trungBinhSao());
            model.addAttribute("keyword",      keyword);
            model.addAttribute("soSao",        soSao);
            model.addAttribute("trangThai",    trangThai);
            model.addAttribute("pageTitle",    "Quản lý Đánh giá");
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/danhgia";
    }

    // ══════════════════════════════════════════
    //  6. TIN NHẮN
    // ══════════════════════════════════════════
    @GetMapping(params = "action=tinnhan")
    public String showTinNhan(@AuthenticationPrincipal CustomUserDetails user,
                              @RequestParam(required = false) String kn_id,
                              @RequestParam(required = false) String kn_ten,
                              @RequestParam(required = false) String kn_don,
                              Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "tinnhan");
        if (!hasQuyen(user, "tinnhan")) return "nv/chua-cap-quyen";
        try {
            model.addAttribute("tongChuaDoc",      tinNhanService.demChuaDoc());
            model.addAttribute("pageTitle",        "Tin nhắn");
            model.addAttribute("autoOpenKhachId",  kn_id);
            model.addAttribute("autoOpenKhachTen", kn_ten);
            model.addAttribute("autoOpenDon",      kn_don);
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/tinnhan";
    }

    // ══════════════════════════════════════════
    //  7. KHIẾU NẠI
    // ══════════════════════════════════════════
    @GetMapping(params = "action=khieunai")
    public String showKhieuNai(@AuthenticationPrincipal CustomUserDetails user,
                               @RequestParam(required = false) String trangThai,
                               @RequestParam(required = false) String loaiVanDe,
                               @RequestParam(required = false) String tuNgay,
                               @RequestParam(required = false) String denNgay,
                               @RequestParam(required = false) String tuKhoa,
                               @RequestParam(defaultValue = "1") int page,
                               Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "khieunai");
        if (!hasQuyen(user, "khieunai")) return "nv/chua-cap-quyen";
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
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/khieunai";
    }

    // ══════════════════════════════════════════
    //  8. KHUYẾN MÃI
    // ══════════════════════════════════════════
    @GetMapping(params = "action=khuyenmai")
    public String showKhuyenMai(@AuthenticationPrincipal CustomUserDetails user,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String loaiGiam,
                                @RequestParam(required = false) String trangThai,
                                Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "khuyenmai");
        if (!hasQuyen(user, "khuyenmai")) return "nv/chua-cap-quyen";
        try {
            model.addAttribute("danhSach",       khuyenMaiService.getAll(keyword, loaiGiam, trangThai));
            model.addAttribute("keyword",        keyword);
            model.addAttribute("loaiGiam",       loaiGiam);
            model.addAttribute("trangThai",      trangThai);
            model.addAttribute("demDangChay",    khuyenMaiService.demDangChay());
            model.addAttribute("tongTienDaGiam", khuyenMaiService.tongTienDaGiam());
            model.addAttribute("pageTitle",      "Quản lý Khuyến mãi");
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/khuyenmai";
    }

    // ══════════════════════════════════════════
    //  9. KHÁCH HÀNG
    // ══════════════════════════════════════════
    @GetMapping(params = "action=khachhang")
    public String showKhachHang(@AuthenticationPrincipal CustomUserDetails user,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String hang,
                                @RequestParam(required = false) String trangThai,
                                Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "khachhang");
        if (!hasQuyen(user, "khachhang")) return "nv/chua-cap-quyen";
        try {
            model.addAttribute("danhSach",       khachHangService.getDanhSach(keyword, hang, trangThai));
            model.addAttribute("tongKhachHang",  khachHangService.demTong());
            model.addAttribute("khachMoiThang",  khachHangService.demKhachMoiThang());
            model.addAttribute("khachVip",       khachHangService.demKhachVip());
            model.addAttribute("keyword",        keyword);
            model.addAttribute("hang",           hang);
            model.addAttribute("trangThai",      trangThai);
            model.addAttribute("pageTitle",      "Quản lý Khách hàng");

            java.util.List<java.util.List<String>> avatarColors = java.util.List.of(
                java.util.List.of("#FDECEA", "#E53935"),
                java.util.List.of("#E8F5E9", "#43A047"),
                java.util.List.of("#E3F2FD", "#1E88E5"),
                java.util.List.of("#FFF3E0", "#FB8C00"),
                java.util.List.of("#F3E5F5", "#8E24AA"),
                java.util.List.of("#E0F7FA", "#00ACC1"),
                java.util.List.of("#FCE4EC", "#D81B60"),
                java.util.List.of("#F9FBE7", "#C0CA33")
            );
            model.addAttribute("avatarColors", avatarColors);
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/khachhang";
    }

    // ══════════════════════════════════════════
    //  10. HẠNG THÀNH VIÊN
    // ══════════════════════════════════════════
    @GetMapping(params = "action=hangtv")
    public String showHangThanhVien(@AuthenticationPrincipal CustomUserDetails user,
                                    Model model, HttpSession session) {
        addCommonAttributes(model, user, session, "hangtv");
        if (!hasQuyen(user, "hangtv")) return "nv/chua-cap-quyen";
        try {
            String successMsg = (String) session.getAttribute("successMsg");
            String errorMsg   = (String) session.getAttribute("errorMsg");
            if (successMsg != null) { model.addAttribute("successMsg", successMsg); session.removeAttribute("successMsg"); }
            if (errorMsg   != null) { model.addAttribute("errorMsg",   errorMsg);   session.removeAttribute("errorMsg"); }

            model.addAttribute("listHang",    hangThanhVienService.getAllSimple());
            model.addAttribute("tongHang",    hangThanhVienService.demTongHang());
            model.addAttribute("tongKhach",   hangThanhVienService.demTongKhachTheoHang());
            model.addAttribute("pageTitle",   "Quản lý Hạng thành viên");
        } catch (Exception e) { e.printStackTrace(); }
        return "admin/hangtv";
    }

    // ══════════════════════════════════════════
    //  ĐĂNG XUẤT
    // ══════════════════════════════════════════
    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }
        return "redirect:/login?logout";
    }

    // ── POST: Thêm món ăn ───────────────────────────────────────────────────
    @PostMapping(params = "action=monan-them")
    public String postThemMonAn(@AuthenticationPrincipal CustomUserDetails user,
                                @RequestParam Map<String, String> params,
                                @RequestParam(value = "hinhAnh", required = false) MultipartFile hinhAnhFile,
                                HttpSession session) {
        if (!hasQuyen(user, "monan")) return "redirect:/login";
        MonAn m = buildMonAnFromParams(params);
        m.setHinhAnh(uploadAnh(hinhAnhFile, null));
        boolean ok = adminMonAnService.insert(m);
        session.setAttribute("msg", ok ? "Thêm món ăn thành công!" : "Thêm thất bại!");
        return "redirect:/nv?action=monan";
    }

    // ── POST: Sửa món ăn ────────────────────────────────────────────────────
    @PostMapping(params = "action=monan-sua")
    public String postSuaMonAn(@AuthenticationPrincipal CustomUserDetails user,
                               @RequestParam Map<String, String> params,
                               @RequestParam(value = "hinhAnh", required = false) MultipartFile hinhAnhFile,
                               HttpSession session) {
        if (!hasQuyen(user, "monan")) return "redirect:/login";
        MonAn m = buildMonAnFromParams(params);
        m.setMonAnId(Integer.parseInt(params.get("monAnId")));
        m.setHinhAnh(uploadAnh(hinhAnhFile, params.get("hinhAnhCu")));
        boolean ok = adminMonAnService.update(m);
        session.setAttribute("msg", ok ? "Cập nhật thành công!" : "Cập nhật thất bại!");
        return "redirect:/nv?action=monan";
    }

        // ══════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════

    private boolean hasQuyen(CustomUserDetails user, String trang) {
        return user != null && user.isNhanVien() && user.hasQuyen(trang);
    }

    private void addCommonAttributes(Model model, CustomUserDetails user,
                                     HttpSession session, String currentPage) {
        if (user != null && user.getNhanVien() != null) {
            model.addAttribute("nhanvien", user.getNhanVien());
            model.addAttribute("danhSachQuyen", user.getNhanVien().getDanhSachQuyen());
        }
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("isNhanVien", true);

        if (session != null) {
            String msg = (String) session.getAttribute("msg");
            if (msg != null) {
                model.addAttribute("msg", msg);
                session.removeAttribute("msg");
            }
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
            return "/assets/images/" + newFileName;
        } catch (Exception e) {
            e.printStackTrace();
            return hinhAnhCu != null ? hinhAnhCu : "";
        }
    }
}
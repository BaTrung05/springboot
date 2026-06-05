package com.savora.datdoan.controller;

import com.savora.datdoan.entity.CartItem;
import com.savora.datdoan.entity.KhuyenMai;
import com.savora.datdoan.entity.MonAn;
import com.savora.datdoan.entity.TaiKhoan;
import com.savora.datdoan.service.DonHangService;
import com.savora.datdoan.service.KhuyenMaiService;
import com.savora.datdoan.service.MonAnService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired private MonAnService    monAnService;
    @Autowired private KhuyenMaiService khuyenMaiService;
    @Autowired private DonHangService  donHangService;

    // ── Thêm món vào giỏ ──
    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addToCart(
            @RequestParam(required = false) String monAnId,
            @RequestParam(required = false) String id,
            @RequestParam(defaultValue = "1") int soLuong,
            HttpSession session) {
        try {
            String idStr = monAnId != null ? monAnId : id;
            if (idStr == null) return badRequest("Thiếu monAnId");

            MonAn mon = monAnService.getById(Integer.parseInt(idStr));
            if (mon == null) return badRequest("Món ăn không tồn tại");

            List<CartItem> cart = getCart(session);
            boolean found = false;
            for (CartItem item : cart) {
                if (item.getMonAn().getMonAnId() == mon.getMonAnId()) {
                    item.setSoLuong(item.getSoLuong() + soLuong);
                    found = true; break;
                }
            }
            if (!found) cart.add(new CartItem(mon, soLuong));
            session.setAttribute("cart", cart);
            recalcKhuyenMai(session, cart);

            int tongSoLuong = cart.stream().mapToInt(CartItem::getSoLuong).sum();
            return ok(Map.of("success", true, "cartCount", tongSoLuong));
        } catch (Exception e) {
            return serverError("Lỗi hệ thống");
        }
    }

    // ── Cập nhật số lượng ──
    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> updateCart(
            @RequestParam int monAnId,
            @RequestParam int soLuong,
            HttpSession session) {
        try {
            List<CartItem> cart = getCart(session);
            if (soLuong <= 0) cart.removeIf(i -> i.getMonAn().getMonAnId() == monAnId);
            else cart.stream().filter(i -> i.getMonAn().getMonAnId() == monAnId)
                              .findFirst().ifPresent(i -> i.setSoLuong(soLuong));
            session.setAttribute("cart", cart);
            recalcKhuyenMai(session, cart);
            return tongTienResponse(session, cart);
        } catch (Exception e) {
            return serverError("Lỗi hệ thống");
        }
    }

    // ── Xóa món ──
    @PostMapping("/remove")
    public ResponseEntity<Map<String, Object>> removeFromCart(
            @RequestParam int monAnId, HttpSession session) {
        List<CartItem> cart = getCart(session);
        cart.removeIf(i -> i.getMonAn().getMonAnId() == monAnId);
        session.setAttribute("cart", cart);
        recalcKhuyenMai(session, cart);
        return tongTienResponse(session, cart);
    }

    // ── Áp dụng mã giảm giá ──
    @PostMapping("/apply-ma")
    public ResponseEntity<Map<String, Object>> applyMaGiamGia(
            @RequestParam String maCode, HttpSession session) {
        try {
            List<CartItem> cart = getCart(session);
            if (cart.isEmpty()) return badRequest("Giỏ hàng đang trống!");

            double tongTien = tinhTongTien(cart);
            int userId = getUserId(session);

            KhuyenMai km = khuyenMaiService.validateMa(maCode, tongTien, userId == 0 ? null : userId);
            double tienGiam    = khuyenMaiService.tinhTienGiam(km, tongTien);
            double tongSauGiam = tongTien - tienGiam;

            session.setAttribute("maKhuyenMai", km);
            session.setAttribute("tienGiam",     tienGiam);
            
            session.setAttribute("tongSauGiam",  tongSauGiam);

            String moTaMa = "PERCENT".equals(km.getLoaiGiam())
                ? String.format("Giảm %.0f%%", km.getGiaTriGiam().doubleValue())
                : String.format("Giảm %,.0f₫", km.getGiaTriGiam().doubleValue());

            return ok(Map.of(
                "success", true,
                "message", "Áp dụng mã thành công!",
                "maCode", km.getMaCode(),
                "moTaMa", moTaMa,
                "tongTien", (long) tongTien,
                "tienGiam", (long) tienGiam,
                "tongSauGiam", (long) tongSauGiam
            ));
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return serverError("Lỗi hệ thống: " + e.getMessage());
        }
    }

    // ── Danh sách mã khuyến mãi đang hoạt động ──
    @GetMapping("/vouchers")
    public ResponseEntity<List<KhuyenMai>> getVouchers() {
        List<KhuyenMai> list = khuyenMaiService.getAll(null, null, "ACTIVE");
        return ResponseEntity.ok(list);
    }

    // ── Bỏ mã giảm giá ──
    @PostMapping("/remove-ma")
    public ResponseEntity<Map<String, Object>> removeMaGiamGia(HttpSession session) {
        session.removeAttribute("maKhuyenMai");
        session.removeAttribute("tienGiam");
        session.removeAttribute("tongSauGiam");
        double tongTien = tinhTongTien(getCart(session));
        return ok(Map.of("success", true, "tongTien", (long) tongTien));
    }

    // ── Đặt hàng ──
    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> checkout(
            @RequestParam String tenKhach,
            @RequestParam String sdt,
            @RequestParam String diaChi,
            @RequestParam(defaultValue = "Thanh toán khi nhận hàng") String hinhThuc,
            @RequestParam(required = false, defaultValue = "") String ghiChu,
            HttpSession session) {
        try {
            List<CartItem> cart = getCart(session);
            if (cart.isEmpty()) return badRequest("Giỏ hàng đang trống!");

            double tongTien = tinhTongTien(cart);
            int taiKhoanId  = getUserId(session);

            // Tính giảm hạng thành viên — lấy từ DB qua hangThanhVienObj
            double tienGiamThanhVien = 0;
            TaiKhoan tk = (TaiKhoan) session.getAttribute("taikhoan");
            if (tk != null && tk.getHangThanhVienObj() != null) {
                int pct = tk.getHangThanhVienObj().getPhanTramGiam();
                if (pct > 0) tienGiamThanhVien = tongTien * pct / 100.0;
            }

            double tienGiamCoupon = getTienGiam(session);
            double tongSauGiam    = Math.max(0, tongTien - tienGiamThanhVien - tienGiamCoupon);

            int donHangId = donHangService.insertDonHang(
                tenKhach.trim(), sdt.trim(), diaChi.trim(),
                hinhThuc, ghiChu.trim(), tongSauGiam, taiKhoanId);

            if (donHangId <= 0) return badRequest("Không thể tạo đơn hàng!");

            donHangService.insertChiTiet(donHangId, cart);

            KhuyenMai km = (KhuyenMai) session.getAttribute("maKhuyenMai");
            if (km != null && km.getId() > 0) khuyenMaiService.tangLuotDung(km.getId());

            session.removeAttribute("cart");
            session.removeAttribute("maKhuyenMai");
            session.removeAttribute("tienGiam");
            session.removeAttribute("tongSauGiam");

            return ok(Map.of("status", "ok", "donHangId", donHangId));
        } catch (Exception e) {
            e.printStackTrace();
            return serverError("Lỗi hệ thống: " + e.getMessage());
        }
    }

    // ── Helpers ──
    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        return cart != null ? cart : new ArrayList<>();
    }

    private double getTienGiam(HttpSession session) {
        Object obj = session.getAttribute("tienGiam");
        return obj instanceof Double d ? d : 0.0;
    }

    private int getUserId(HttpSession session) {
        TaiKhoan tk = (TaiKhoan) session.getAttribute("taikhoan");
        return tk != null ? tk.getTaiKhoanId() : 0;
    }

    private double tinhTongTien(List<CartItem> cart) {
        return cart.stream().mapToDouble(i -> i.getMonAn().getDonGia() * i.getSoLuong()).sum();
    }

    private void recalcKhuyenMai(HttpSession session, List<CartItem> cart) {
        KhuyenMai km = (KhuyenMai) session.getAttribute("maKhuyenMai");
        if (km == null) return;
        double tongTien = tinhTongTien(cart);
        if (km.getDonHangToiThieu() != null && tongTien < km.getDonHangToiThieu().doubleValue()) {
            session.removeAttribute("maKhuyenMai");
            session.removeAttribute("tienGiam");
            session.removeAttribute("tongSauGiam");
            return;
        }
        double tienGiam = khuyenMaiService.tinhTienGiam(km, tongTien);
        session.setAttribute("tienGiam",    tienGiam);
        session.setAttribute("tongSauGiam", tongTien - tienGiam);
    }

    private ResponseEntity<Map<String, Object>> tongTienResponse(HttpSession session, List<CartItem> cart) {
        double tongTien    = tinhTongTien(cart);
        double tienGiam    = getTienGiam(session);
        double tongSauGiam = tongTien - tienGiam;
        return ok(Map.of("success", true,
                "tongTien", (long) tongTien,
                "tienGiam", (long) tienGiam,
                "tongSauGiam", (long) tongSauGiam));
    }

    private ResponseEntity<Map<String, Object>> ok(Map<String, Object> body) {
        return ResponseEntity.ok(body);
    }

    private ResponseEntity<Map<String, Object>> badRequest(String msg) {
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", msg));
    }

    private ResponseEntity<Map<String, Object>> serverError(String msg) {
        return ResponseEntity.internalServerError().body(Map.of("success", false, "message", msg));
    }
}
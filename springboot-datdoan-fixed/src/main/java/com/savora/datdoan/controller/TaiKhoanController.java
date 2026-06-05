package com.savora.datdoan.controller;

import com.savora.datdoan.entity.*;
import com.savora.datdoan.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class TaiKhoanController {

    @Autowired private TaiKhoanService      taiKhoanService;
    @Autowired private DonHangService       donHangService;
    @Autowired private HangThanhVienService hangThanhVienService;
    @Autowired private NhanVienService      nhanVienService;
    @Autowired private PasswordEncoder      passwordEncoder;

    // ── Trang đăng nhập / đăng ký ──
    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    // ── Đăng nhập ──
    @PostMapping("/login")
    public String dangNhap(@RequestParam String hoTen,
                           @RequestParam String matKhau,
                           HttpSession session, Model model) {

        System.out.println("=== LOGIN hoTen=[" + hoTen + "] matKhau=[" + matKhau + "]");

        TaiKhoan tk = taiKhoanService.dangNhap(hoTen, matKhau);
        System.out.println("=== TaiKhoan: " + tk);

        if (tk != null) {
            // Lấy hạng theo chi tiêu thực tế (không phụ thuộc cột HangId trong DB)
            HangThanhVien hang = hangThanhVienService.getHangCuaKhach(tk.getTongChiTieu());
            System.out.println("=== tongChiTieu: " + tk.getTongChiTieu());
            System.out.println("=== hang: " + (hang != null ? hang.getTenHang() + " - " + hang.getPhanTramGiam() + "%" : "NULL"));
            tk.setHangThanhVienObj(hang);
            session.setAttribute("taikhoan", tk);
            session.setAttribute("hangThanhVien", hang);
            return "admin".equals(tk.getVaiTro()) ? "redirect:/admin" : "redirect:/home";
        }

        NhanVien nv = nhanVienService.login(hoTen, matKhau);
        System.out.println("=== NhanVien: " + nv);

        if (nv != null) {
            session.setAttribute("nhanvien", nv);
            return "redirect:/admin";
        }
        model.addAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng!");
        return "login";
    }

    // ── Đăng ký ──
    @PostMapping("/register")
    public String dangKy(@RequestParam String hoTen,
                         @RequestParam String matKhau,
                         @RequestParam String email,
                         @RequestParam(required = false) String soDienThoai,
                         @RequestParam(required = false) String diaChi,
                         Model model) {
        if (taiKhoanService.tenTonTai(hoTen)) {
            model.addAttribute("error", "Tên đăng nhập đã tồn tại!");
            return "register";
        }
        TaiKhoan tk = new TaiKhoan();
        tk.setHoTen(hoTen);
        tk.setMatKhau(passwordEncoder.encode(matKhau)); // ← thay vì setMatKhau(matKhau)
        tk.setEmail(email);
        tk.setSoDienThoai(soDienThoai);
        tk.setDiaChi(diaChi);
        boolean ok = taiKhoanService.dangKy(tk);
        if (!ok) {
            model.addAttribute("error", "Đăng ký thất bại, vui lòng thử lại!");
            return "register";
        }
        return "redirect:/login?registered=true";
    }

    // ── Đăng xuất ──
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/home";
    }

    // ── Trang tài khoản ──
    @GetMapping("/taikhoan")
    public String taiKhoanPage(@RequestParam(defaultValue = "thongtin") String tab,
                                HttpSession session, Model model) {
        TaiKhoan tkSession = (TaiKhoan) session.getAttribute("taikhoan");
        if (tkSession == null) return "redirect:/login";

        System.out.println("=== tkSession ID: " + tkSession.getTaiKhoanId());

        TaiKhoan tk = taiKhoanService.getById(tkSession.getTaiKhoanId());

        System.out.println("=== tk tongChiTieu: " + tk.getTongChiTieu());

        session.setAttribute("taikhoan", tk);

        List<DonHang> donHangHienThi = donHangService.getDonHangHienThiTheoUser(tk.getTaiKhoanId());
        List<DonHang> lichSuDonHang  = donHangService.getLichSuDonHangTheoUser(tk.getTaiKhoanId());
        HangThanhVien hangHienTai    = hangThanhVienService.getHangCuaKhach(tk.getTongChiTieu());
        HangThanhVien hangTiepTheo   = hangThanhVienService.getHangTiepTheo(tk.getTongChiTieu());
        List<HangThanhVien> allHang  = hangThanhVienService.getAllSimple();

        // Cập nhật lại hạng trong session
        session.setAttribute("hangThanhVien", hangHienTai);

        int phanTram;
        if (hangTiepTheo == null) {
            phanTram = 100;
        } else if (hangHienTai == null) {
            phanTram = 0;
        } else {
            double nguongTiepTheo = hangTiepTheo.getDieuKienChi();
            phanTram = nguongTiepTheo > 0
                ? (int) Math.min(100, Math.max(2,
                    tk.getTongChiTieu() * 100.0 / nguongTiepTheo))
                : 100;
        }

        model.addAttribute("taiKhoan",  tk);
        model.addAttribute("activeTab", tab);
        model.addAttribute("donHangHienThi", donHangHienThi);
        model.addAttribute("lichSuDonHang",  lichSuDonHang);
        model.addAttribute("hangHienTai",    hangHienTai);
        model.addAttribute("hangTiepTheo",   hangTiepTheo);
        model.addAttribute("allHang",        allHang);
        model.addAttribute("phanTram",       phanTram);
        return "taikhoan";
    }

    // ── Cập nhật thông tin ──
    @PostMapping("/taikhoan/capnhat")
    public String capNhatThongTin(@RequestParam String hoTen,
                                   @RequestParam String soDienThoai,
                                   @RequestParam String diaChi,
                                   @RequestParam String email,
                                   @RequestParam(required = false) String ngaySinh,
                                   @RequestParam(required = false) String anhDaiDien,
                                   HttpSession session) {
        TaiKhoan tk = (TaiKhoan) session.getAttribute("taikhoan");
        if (tk == null) return "redirect:/login";
        taiKhoanService.capNhatThongTin(tk.getTaiKhoanId(), hoTen, soDienThoai, diaChi, email, ngaySinh, anhDaiDien);
        TaiKhoan tkMoi = taiKhoanService.getById(tk.getTaiKhoanId());
        session.setAttribute("taikhoan", tkMoi);
        HangThanhVien hang = hangThanhVienService.getHangCuaKhach(tkMoi.getTongChiTieu());
        session.setAttribute("hangThanhVien", hang);
        return "redirect:/taikhoan?tab=thongtin&msg=success";
    }

    // ── Quên mật khẩu ──
    @GetMapping("/quenmatkhau")
    public String quenMatKhauPage() { return "quenmatkhau"; }

    @PostMapping("/quenmatkhau")
    public String quenMatKhau(@RequestParam String hoTen,
                               @RequestParam String soDienThoai,
                               @RequestParam String matKhauMoi,
                               @RequestParam String xacNhan,
                               Model model) {
        if (!matKhauMoi.equals(xacNhan)) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp!");
            return "quenmatkhau";
        }

        // ✅ Encode trước khi truyền vào service
        String matKhauDaMaHoa = passwordEncoder.encode(matKhauMoi);

        int result = taiKhoanService.resetMatKhau(hoTen, soDienThoai, matKhauDaMaHoa);
        if (result == -1) {
            model.addAttribute("error", "Tên đăng nhập hoặc số điện thoại không đúng!");
            return "quenmatkhau";
        }
        if (result == 2) {
            model.addAttribute("error", "Có lỗi xảy ra, vui lòng thử lại!");
            return "quenmatkhau";
        }
        return "redirect:/login?msg=reset";
    }

    // ── Đổi mật khẩu ──
    @PostMapping("/taikhoan/doimatkhau")
    public String doiMatKhau(@RequestParam String matKhauCu,
                              @RequestParam String matKhauMoi,
                              HttpSession session, Model model) {
        TaiKhoan tk = (TaiKhoan) session.getAttribute("taikhoan");
        if (tk == null) return "redirect:/login";
        int result = taiKhoanService.doiMatKhau(tk.getTaiKhoanId(), matKhauCu, matKhauMoi);
        String msg = (result == 1) ? "success" : (result == -1 ? "wrong" : "error");
        return "redirect:/taikhoan?tab=matkhau&msg=" + msg;
    }
}
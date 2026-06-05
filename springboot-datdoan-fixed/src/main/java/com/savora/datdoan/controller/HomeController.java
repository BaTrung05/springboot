package com.savora.datdoan.controller;

import com.savora.datdoan.entity.*;
import com.savora.datdoan.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class HomeController {

    @Autowired private MonAnService    monAnService;
    @Autowired private DonHangService  donHangService;
    @Autowired private DanhMucService  danhMucService;
    @Autowired private PhongCachService phongCachService;

    @GetMapping("/home")
    public String home(@RequestParam(defaultValue = "Asia") String phongCach,
                       HttpSession session, Model model) {
        model.addAttribute("phongCach",   phongCach);
        model.addAttribute("danhSachPC",  phongCachService.getAll());

        List<DanhMuc> listDanhMuc = danhMucService.getDanhMucHienThi();
        model.addAttribute("listDanhMuc", listDanhMuc);

        Map<Integer, List<MonAn>> monAnTheoDanhMuc = new LinkedHashMap<>();
        int tongMonAn = 0; // ← THÊM DÒNG NÀY
        for (DanhMuc dm : listDanhMuc) {
            List<MonAn> danhSach = monAnService.getMonAnDaDang(phongCach, dm.getDanhMucId());
            monAnTheoDanhMuc.put(dm.getDanhMucId(), danhSach);
            tongMonAn += danhSach.size(); // ← THÊM DÒNG NÀY
        }
        model.addAttribute("monAnTheoDanhMuc", monAnTheoDanhMuc);
        model.addAttribute("tongMonAn", tongMonAn); // ← THÊM DÒNG NÀY

        TaiKhoan tk = (TaiKhoan) session.getAttribute("taikhoan");
        if (tk != null) {
            model.addAttribute("listDonHang",
                donHangService.getDonHangHienThiTheoUser(tk.getTaiKhoanId()));
        }
        return "home";
    }
}
package com.savora.datdoan.service;

import com.savora.datdoan.entity.CartItem;
import com.savora.datdoan.entity.DonHang;
import com.savora.datdoan.entity.DonHangChiTiet;
import com.savora.datdoan.repository.DonHangDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DonHangService {
    @Autowired private DonHangDAO donHangDAO;

    // ── Khách hàng ──────────────────────────────────────────
    public int insertDonHang(String tenKhach, String sdt, String diaChi,
                              String hinhThuc, String ghiChu, double tongTien, int taiKhoanId) {
        return donHangDAO.insertDonHang(tenKhach, sdt, diaChi, hinhThuc, ghiChu, tongTien, taiKhoanId);
    }
    public void insertChiTiet(int donHangId, List<CartItem> cart)   { donHangDAO.insertChiTiet(donHangId, cart); }
    public List<DonHang> getDonHangHienThiTheoUser(int userId)      { return donHangDAO.getDonHangHienThiTheoUser(userId); }
    public List<DonHang> getLichSuDonHangTheoUser(int userId)       { return donHangDAO.getLichSuDonHangTheoUser(userId); }

    // ── Admin — danh sách & chi tiết ────────────────────────
    public List<DonHang> getAllDonHang()                             { return donHangDAO.getAllDonHang(); }
    public DonHang getById(int id)                                   { return donHangDAO.getById(id); }
    public List<DonHangChiTiet> getChiTietByDonHangId(int id)       { return donHangDAO.getChiTietByDonHangId(id); }
    public boolean updateTrangThai(int id, int trangThai)            { return donHangDAO.updateTrangThai(id, trangThai); }

    // ── Admin — thống kê dashboard ──────────────────────────
    public double getDoanhThuHomNay()                                { return donHangDAO.getDoanhThuHomNay(); }
    public double getDoanhThuHomQua()                                { return donHangDAO.getDoanhThuHomQua(); }
    public double getDoanhThuThangNay()                              { return donHangDAO.getDoanhThuThangNay(); }
    public double getDoanhThuThangTruoc()                            { return donHangDAO.getDoanhThuThangTruoc(); }
    public double getDoanhThuNamNay()                                { return donHangDAO.getDoanhThuNamNay(); }
    public int getTongDonHang()                                      { return donHangDAO.getTongDonHang(); }
    public int getDonHomNay()                                        { return donHangDAO.getDonHomNay(); }
    public Map<Integer, Integer> thongKeTrangThaiDon()               { return donHangDAO.thongKeTrangThaiDon(); }
    public Map<String, Double> getDoanhThu7Ngay()                    { return donHangDAO.getDoanhThu7Ngay(); }
    public Map<String, Double> getDoanhThu12Thang()                  { return donHangDAO.getDoanhThu12Thang(); }
    public Map<String, Double> getDoanhThuTheoKhoang(String f, String t) { return donHangDAO.getDoanhThuTheoKhoang(f, t); }
    public int[] getThongKeTheoGio()                                 { return donHangDAO.getThongKeTheoGio(); }
    public List<Map<String, Object>> getTopMonBanChay(int limit)     { return donHangDAO.getTopMonBanChay(limit); }
    public int getTongKhachHang()                                    { return donHangDAO.getTongKhachHang(); }
    public int getKhachMoiTuanNay()                                  { return donHangDAO.getKhachMoiTuanNay(); }
    public List<Map<String, Object>> getTopKhachVip(int limit)       { return donHangDAO.getTopKhachVip(limit); }
    public int[] thongKeSao()                                        { return donHangDAO.thongKeSao(); }
}
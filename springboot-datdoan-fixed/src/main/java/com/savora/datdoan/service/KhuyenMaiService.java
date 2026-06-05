package com.savora.datdoan.service;

import com.savora.datdoan.entity.KhuyenMai;
import com.savora.datdoan.repository.KhuyenMaiDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KhuyenMaiService {
    @Autowired private KhuyenMaiDAO khuyenMaiDAO;

    // ── Dùng cho khách hàng ─────────────────────────────────
    public KhuyenMai validateMa(String maCode, double tongTien, Integer userId) {
        KhuyenMai km = khuyenMaiDAO.getByMaCode(maCode);
        if (km == null) throw new IllegalArgumentException("Mã giảm giá không hợp lệ hoặc đã hết hạn!");
        if (km.getDonHangToiThieu() != null && tongTien < km.getDonHangToiThieu().doubleValue())
            throw new IllegalArgumentException("Đơn hàng chưa đạt tối thiểu " + km.getDonHangToiThieu() + "₫!");
        if (km.getTongLuotDung() != null && km.getSoLuotDaDung() >= km.getTongLuotDung())
            throw new IllegalArgumentException("Mã giảm giá đã hết lượt sử dụng!");
        return km;
    }

    public double tinhTienGiam(KhuyenMai km, double tongTien) {
        if (km == null) return 0;
        double giam = "PERCENT".equals(km.getLoaiGiam())
            ? tongTien * km.getGiaTriGiam().doubleValue() / 100
            : km.getGiaTriGiam().doubleValue();
        if (km.getGiamToiDa() != null) giam = Math.min(giam, km.getGiamToiDa().doubleValue());
        return Math.min(giam, tongTien);
    }

    public void tangLuotDung(int id)                            { khuyenMaiDAO.tangLuotDung(id); }

    // ── Dùng cho Admin ──────────────────────────────────────
    public List<KhuyenMai> getAll(String keyword, String loaiGiam, String trangThai) {
        return khuyenMaiDAO.getAll(keyword, loaiGiam, trangThai);
    }
    public KhuyenMai getById(int id)                            { return khuyenMaiDAO.getById(id); }
    public int demDangChay()                                    { return khuyenMaiDAO.demDangChay(); }
    public double tongTienDaGiam()                              { return khuyenMaiDAO.tongTienDaGiam(); }
    public void doiTrangThai(int id, String tt)                 { khuyenMaiDAO.doiTrangThai(id, tt); }
    public void delete(int id)                                  { khuyenMaiDAO.delete(id); }
    public void insert(KhuyenMai km)                            { khuyenMaiDAO.insert(km); }
    public void update(KhuyenMai km)                            { khuyenMaiDAO.update(km); }
}
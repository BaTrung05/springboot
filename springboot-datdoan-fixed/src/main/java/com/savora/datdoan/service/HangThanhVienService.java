package com.savora.datdoan.service;

import com.savora.datdoan.entity.HangThanhVien;
import com.savora.datdoan.repository.HangThanhVienDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HangThanhVienService {
    @Autowired private HangThanhVienDAO hangThanhVienDAO;

    public HangThanhVien getHangCuaKhach(double tongChiTieu)    { return hangThanhVienDAO.getHangCuaKhach(tongChiTieu); }
    public HangThanhVien getHangTiepTheo(double tongChiTieu)    { return hangThanhVienDAO.getHangTiepTheo(tongChiTieu); }
    public List<HangThanhVien> getAllSimple()                    { return hangThanhVienDAO.getAllSimple(); }
    public int demTongHang()                                     { return hangThanhVienDAO.demTongHang(); }
    public int demTongKhachTheoHang()                           { return hangThanhVienDAO.demTongKhachTheoHang(); }
    public boolean insert(HangThanhVien h)                      { return hangThanhVienDAO.insert(h); }
    public boolean update(HangThanhVien h)                      { return hangThanhVienDAO.update(h); }
    public boolean delete(int hangId)                           { return hangThanhVienDAO.delete(hangId); }
}
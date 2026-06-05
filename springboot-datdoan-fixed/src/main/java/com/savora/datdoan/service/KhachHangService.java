package com.savora.datdoan.service;

import com.savora.datdoan.repository.KhachHangDAO;
import com.savora.datdoan.repository.KhachHangDAO.KhachHangDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KhachHangService {

    @Autowired private KhachHangDAO khachHangDAO;

    public List<KhachHangDTO> getDanhSach(String keyword, String hang, String trangThai) {
        return khachHangDAO.getDanhSach(keyword, hang, trangThai);
    }
    public int demTong()                        { return khachHangDAO.demTong(); }
    public int demKhachMoiThang()               { return khachHangDAO.demKhachMoiThang(); }
    public int demKhachVip()                    { return khachHangDAO.demKhachVip(); }
    public int countByHang(String hang)         { return khachHangDAO.countByHang(hang); }
    public void doiTrangThai(int id, String tt) { khachHangDAO.doiTrangThai(id, tt); }
}
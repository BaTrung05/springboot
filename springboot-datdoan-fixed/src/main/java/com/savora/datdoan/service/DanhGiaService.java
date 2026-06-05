package com.savora.datdoan.service;

import com.savora.datdoan.entity.DanhGia;
import com.savora.datdoan.repository.DanhGiaDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DanhGiaService {

    @Autowired private DanhGiaDAO danhGiaDAO;

    public List<DanhGia> getAll(String keyword, String soSao, String trangThai) {
        return danhGiaDAO.getAll(keyword, soSao, trangThai);
    }
    public int demTong()                            { return danhGiaDAO.demTong(); }
    public int demChuaPhanHoi()                     { return danhGiaDAO.demChuaPhanHoi(); }
    public double trungBinhSao()                    { return danhGiaDAO.trungBinhSao(); }
    public boolean phanHoi(int id, String ph)       { return danhGiaDAO.phanHoi(id, ph); }
    public boolean doiTrangThai(int id, int tt)     { return danhGiaDAO.doiTrangThai(id, tt); }
    public boolean delete(int id)                   { return danhGiaDAO.delete(id); }

    public List<Map<String, Object>> getTopRatedMon(int limit) { return danhGiaDAO.getTopRatedMon(limit); }
}
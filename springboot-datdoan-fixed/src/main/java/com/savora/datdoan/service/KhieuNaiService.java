package com.savora.datdoan.service;

import com.savora.datdoan.entity.KhieuNai;
import com.savora.datdoan.repository.KhieuNaiDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class KhieuNaiService {

    @Autowired private KhieuNaiDAO khieuNaiDAO;

    public List<KhieuNai> getAll(String loaiVanDe, String trangThai,
                                  String tuNgay, String denNgay,
                                  String tuKhoa, int page, int pageSize) {
        return khieuNaiDAO.getAll(loaiVanDe, trangThai, tuNgay, denNgay, tuKhoa, page, pageSize);
    }
    public int countAll(String loaiVanDe, String trangThai,
                        String tuNgay, String denNgay, String tuKhoa) {
        return khieuNaiDAO.countAll(loaiVanDe, trangThai, tuNgay, denNgay, tuKhoa);
    }
    public int countTatCa()                             { return khieuNaiDAO.countTatCa(); }
    public int countByTrangThai(String tt)              { return khieuNaiDAO.countByTrangThai(tt); }
    public List<Map<String, Object>> getTopLoaiVanDe(int limit) { return khieuNaiDAO.getTopLoaiVanDe(limit); }
    public void updateTrangThai(int id, String tt)      { khieuNaiDAO.updateTrangThai(id, tt); }
    public void savePhanHoi(int id, String ph)          { khieuNaiDAO.savePhanHoi(id, ph); }
    public void savePhanHoiTuChoi(int id, String lyDo)  { khieuNaiDAO.savePhanHoiTuChoi(id, lyDo); }
}
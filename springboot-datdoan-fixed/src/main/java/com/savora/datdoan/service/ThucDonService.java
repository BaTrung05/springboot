package com.savora.datdoan.service;

import com.savora.datdoan.entity.MonAn;
import com.savora.datdoan.entity.ThucDon;
import com.savora.datdoan.repository.ThucDonDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ThucDonService {

    @Autowired private ThucDonDAO thucDonDAO;

    public ThucDon getOrCreateThucDon() { return thucDonDAO.getOrCreateThucDon(); }

    public List<MonAn> getAllMonAnVoiTrangThai(int maThucDon, String phongCach) {
        return thucDonDAO.getAllMonAnVoiTrangThai(maThucDon, phongCach);
    }

    public Map<String, Integer> thongKeTheoPhongCach(int maThucDon) {
        return thucDonDAO.thongKeTheoPhongCach(maThucDon);
    }

    public boolean goMon(int maThucDon, int monAnId, String phongCach) {
        return thucDonDAO.goMon(maThucDon, monAnId, phongCach);
    }

    public boolean dangMon(int maThucDon, int monAnId, String phongCach, String chuDe) {
        return thucDonDAO.dangMon(maThucDon, monAnId, phongCach, chuDe);
    }
}
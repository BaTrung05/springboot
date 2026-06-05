package com.savora.datdoan.service;

import com.savora.datdoan.entity.MonAn;
import com.savora.datdoan.repository.AdminMonAnDAO;
import com.savora.datdoan.repository.ThucDonDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MonAnService {
    @Autowired private AdminMonAnDAO monAnDAO;
    @Autowired private ThucDonDAO thucDonDAO;

    public MonAn getById(int id) { return monAnDAO.getById(id); }

    public List<MonAn> getMonAnDaDang(String phongCach, int danhMucId) {
        return thucDonDAO.getMonAnDaDang(phongCach, danhMucId);
    }
}

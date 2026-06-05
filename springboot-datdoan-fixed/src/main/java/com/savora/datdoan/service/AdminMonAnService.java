package com.savora.datdoan.service;

import com.savora.datdoan.entity.MonAn;
import com.savora.datdoan.repository.AdminMonAnDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AdminMonAnService {

    @Autowired private AdminMonAnDAO adminMonAnDAO;

    public List<MonAn> getAllMonAn()            { return adminMonAnDAO.getAllMonAn(); }
    public MonAn getById(int id)                { return adminMonAnDAO.getById(id); }
    public boolean insert(MonAn m)              { return adminMonAnDAO.insert(m); }
    public boolean update(MonAn m)              { return adminMonAnDAO.update(m); }
    public boolean delete(int id)               { return adminMonAnDAO.delete(id); }
    public Map<String, Integer> thongKeTheoLoai() { return adminMonAnDAO.thongKeTheoLoai(); }
    public int tongSoMon()                      { return adminMonAnDAO.tongSoMon(); }
}
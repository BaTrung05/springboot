package com.savora.datdoan.service;

import com.savora.datdoan.entity.PhongCach;
import com.savora.datdoan.repository.PhongCachDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PhongCachService {
    @Autowired private PhongCachDAO phongCachDAO;

    public List<PhongCach> getAll()                 { return phongCachDAO.getAll(); }
    public boolean insert(PhongCach pc)             { return phongCachDAO.insert(pc); }
    public boolean update(PhongCach pc)             { return phongCachDAO.update(pc); }
    public boolean delete(int id)                   { return phongCachDAO.delete(id); }
    public boolean doiTrangThai(int id, int tt)     { return phongCachDAO.doiTrangThai(id, tt); }
}
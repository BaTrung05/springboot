package com.savora.datdoan.service;

import com.savora.datdoan.entity.DanhMuc;
import com.savora.datdoan.repository.DanhMucDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DanhMucService {
    @Autowired private DanhMucDAO danhMucDAO;

    public List<DanhMuc> getDanhMucHienThi()        { return danhMucDAO.getDanhMucHienThi(); }
    public List<DanhMuc> getAll()                   { return danhMucDAO.getAll(); }
    public DanhMuc getById(int id)                  { return danhMucDAO.getById(id); }
    public boolean insert(DanhMuc dm)               { return danhMucDAO.insert(dm); }
    public boolean update(DanhMuc dm)               { return danhMucDAO.update(dm); }
    public boolean delete(int id)                   { return danhMucDAO.delete(id); }
    public boolean doiTrangThai(int id, int tt)     { return danhMucDAO.doiTrangThai(id, tt); }
}
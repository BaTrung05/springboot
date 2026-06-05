package com.savora.datdoan.service;

import com.savora.datdoan.repository.TinNhanDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TinNhanService {

    @Autowired private TinNhanDAO tinNhanDAO;

    public int demChuaDoc() { return tinNhanDAO.demChuaDoc(); }
}
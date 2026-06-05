package com.savora.datdoan.entity;

import java.sql.Timestamp;

public class TinNhan {
    private int       id;
    private String    nguoiGui;
    private String    nguoiNhan;
    private String    noiDung;
    private String    loai;      // "TEXT" hoặc "ORDER_CARD"
    private Timestamp thoiGian;
    private boolean   daDoc;

    public TinNhan() {}

    public TinNhan(String nguoiGui, String nguoiNhan, String noiDung) {
        this.nguoiGui  = nguoiGui;
        this.nguoiNhan = nguoiNhan;
        this.noiDung   = noiDung;
        this.loai      = "TEXT";
    }

    // Getters & Setters
    public int       getId()                    { return id; }
    public void      setId(int id)              { this.id = id; }

    public String    getNguoiGui()              { return nguoiGui; }
    public void      setNguoiGui(String v)      { this.nguoiGui = v; }

    public String    getNguoiNhan()             { return nguoiNhan; }
    public void      setNguoiNhan(String v)     { this.nguoiNhan = v; }

    public String    getNoiDung()               { return noiDung; }
    public void      setNoiDung(String v)       { this.noiDung = v; }

    public String    getLoai()                  { return loai; }
    public void      setLoai(String v)          { this.loai = v; }

    public Timestamp getThoiGian()              { return thoiGian; }
    public void      setThoiGian(Timestamp v)   { this.thoiGian = v; }

    public boolean   isDaDoc()                  { return daDoc; }
    public void      setDaDoc(boolean v)        { this.daDoc = v; }
}
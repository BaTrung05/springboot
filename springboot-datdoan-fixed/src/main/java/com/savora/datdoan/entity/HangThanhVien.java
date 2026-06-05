package com.savora.datdoan.entity;

/**
 * Entity cho bảng tblHangThanhVien
 * Thêm method getPhanTramGiam() — parse % từ cột QuyenLoi
 * VD: QuyenLoi = ["Giảm 5%","Ưu tiên hỗ trợ"] → trả về 5
 */
public class HangThanhVien {

    private int    hangId;
    private String tenHang;
    private String icon;
    private String moTa;
    private double dieuKienChi;
    private int    dieuKienDon;
    private String quyenLoi;       // JSON string: ["Giảm 5%","..."]
    private boolean laMacDinh;
    private String trangThai;
    private int    thuTu;
    private int    soKhach;        // dùng trong admin, không lưu DB

    // ── Getters / Setters ──────────────────────────────────────────────────

    public int    getHangId()          { return hangId; }
    public void   setHangId(int v)     { this.hangId = v; }

    public String getTenHang()         { return tenHang; }
    public void   setTenHang(String v) { this.tenHang = v; }

    public String getIcon()            { return icon; }
    public void   setIcon(String v)    { this.icon = v; }

    public String getMoTa()            { return moTa; }
    public void   setMoTa(String v)    { this.moTa = v; }

    public double getDieuKienChi()          { return dieuKienChi; }
    public void   setDieuKienChi(double v)  { this.dieuKienChi = v; }

    public int    getDieuKienDon()          { return dieuKienDon; }
    public void   setDieuKienDon(int v)     { this.dieuKienDon = v; }

    public String getQuyenLoi()        { return quyenLoi; }
    public void   setQuyenLoi(String v){ this.quyenLoi = v; }

    public boolean isLaMacDinh()           { return laMacDinh; }
    public void    setLaMacDinh(boolean v) { this.laMacDinh = v; }

    public String getTrangThai()        { return trangThai; }
    public void   setTrangThai(String v){ this.trangThai = v; }

    public int    getThuTu()            { return thuTu; }
    public void   setThuTu(int v)       { this.thuTu = v; }

    public int    getSoKhach()          { return soKhach; }
    public void   setSoKhach(int v)     { this.soKhach = v; }

    // ── Convert String[] thành JSON array string ───────────────────────────
    /**
     * Dùng trong AdminController khi lưu quyenLoi từ form:
     * String[] ["Giảm 5%", "Ưu tiên hỗ trợ"] → ["Giảm 5%","Ưu tiên hỗ trợ"]
     */
    public static String toJsonArray(String[] arr) {
        if (arr == null || arr.length == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            sb.append("\"").append(arr[i].replace("\"", "\\\"")).append("\"");
            if (i < arr.length - 1) sb.append(",");
        }
        return sb.append("]").toString();
    }

    // ── Parse QuyenLoi JSON string thành List<String> (dùng cho Thymeleaf) ─
    /**
     * Template dùng: th:each="ql : ${h.quyenLoiList}"
     * VD: ["Giảm 5%","Ưu tiên hỗ trợ"] → ["Giảm 5%", "Ưu tiên hỗ trợ"]
     */
    public java.util.List<String> getQuyenLoiList() {
        java.util.List<String> list = new java.util.ArrayList<>();
        if (quyenLoi == null || quyenLoi.trim().isEmpty()) return list;
        String s = quyenLoi.trim();
        // Bỏ dấu [ và ]
        if (s.startsWith("[")) s = s.substring(1);
        if (s.endsWith("]"))   s = s.substring(0, s.length() - 1);
        // Tách từng phần tử "..."
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("\"((?:[^\"\\\\]|\\\\.)*)\"")
            .matcher(s);
        while (m.find()) {
            list.add(m.group(1).replace("\\\"", "\"").replace("\\\\", "\\"));
        }
        return list;
    }

    // ── Parse % giảm giá từ QuyenLoi ──────────────────────────────────────
    /**
     * Tự động parse phần trăm giảm giá từ cột QuyenLoi.
     * VD: ["Giảm 5%","Ưu tiên hỗ trợ"]  → 5
     *     ["Giảm 10%","..."]             → 10
     *     ["Giảm 40%"]                   → 40
     *     ["Tích điểm","Hỗ trợ cơ bản"] → 0  (không có %)
     */
    public int getPhanTramGiam() {
        if (quyenLoi == null || quyenLoi.isEmpty()) return 0;
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("Gi[aả]m\\s*(\\d+)%")
            .matcher(quyenLoi);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }
}
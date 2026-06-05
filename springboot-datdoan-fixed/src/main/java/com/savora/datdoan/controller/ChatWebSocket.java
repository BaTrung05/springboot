package com.savora.datdoan.controller;

import com.savora.datdoan.repository.TinNhanDAO;
import com.savora.datdoan.entity.ChatMessage;
import com.savora.datdoan.entity.TinNhan;
import com.savora.datdoan.security.CustomUserDetails;

import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;

@ServerEndpoint(value = "/ws/chat", configurator = HttpSessionConfigurator.class)
public class ChatWebSocket {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm");

    /** email → Session  (khách hàng đang kết nối) */
    private static final Map<String, Session> KHACH_SESSIONS = new ConcurrentHashMap<>();

    /** Tập hợp session của admin/nhân viên đang mở trang tin nhắn */
    private static final Map<String, Session> ADMIN_SESSIONS = new ConcurrentHashMap<>();

    private final TinNhanDAO dao = new TinNhanDAO();

    // ────────────────────────────────────────────────────────────────────
    //  KẾT NỐI
    // ────────────────────────────────────────────────────────────────────
    @OnOpen
    public void onOpen(Session wsSession, EndpointConfig config) {
        System.out.println("=== WebSocket onOpen called ===");
        jakarta.servlet.http.HttpSession httpSess = HttpSessionConfigurator.getHttpSession(config);
        System.out.println("httpSess: " + httpSess);

        if (httpSess == null) { closeQuietly(wsSession); return; }

        // ── Bước 1: thử lấy từ Spring Security context (Admin + NhanVien) ──
        String email    = null;
        boolean isStaff = false; // true = admin hoặc nhân viên

        try {
            SecurityContext sc = (SecurityContext) httpSess.getAttribute(
                    "SPRING_SECURITY_CONTEXT");
            if (sc != null) {
                Authentication auth = sc.getAuthentication();
                if (auth != null && auth.isAuthenticated()
                        && auth.getPrincipal() instanceof CustomUserDetails ud) {
                    if (ud.isAdmin() && ud.getTaiKhoan() != null) {
                        email   = ud.getTaiKhoan().getEmail();
                        isStaff = true;
                    } else if (ud.isNhanVien() && ud.getNhanVien() != null) {
                        email   = ud.getNhanVien().getEmail();
                        isStaff = true;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Spring Security context not found, fallback to session");
        }

        // ── Bước 2: fallback — session cũ (TaiKhoan attribute) ──
        if (email == null) {
            com.savora.datdoan.entity.TaiKhoan tk =
                (com.savora.datdoan.entity.TaiKhoan) httpSess.getAttribute("taikhoan");
            if (tk == null) { closeQuietly(wsSession); return; }
            email   = tk.getEmail();
            isStaff = "ADMIN".equalsIgnoreCase(tk.getVaiTro());
        }

        System.out.println("=== WS onOpen: email=" + email + " isStaff=" + isStaff);

        if (isStaff) {
            ADMIN_SESSIONS.put(wsSession.getId(), wsSession);
        } else {
            KHACH_SESSIONS.put(email, wsSession);
            wsSession.getUserProperties().put("email", email);
        }
        wsSession.getUserProperties().put("isAdmin", isStaff);
    }

    // ────────────────────────────────────────────────────────────────────
    //  NHẬN TIN NHẮN
    // ────────────────────────────────────────────────────────────────────
    @OnMessage
    public void onMessage(String rawJson, Session wsSession) {
        ChatMessage msg = ChatMessage.fromJson(rawJson);
        boolean isAdmin = Boolean.TRUE.equals(wsSession.getUserProperties().get("isAdmin"));
        String now = LocalDateTime.now().format(FMT);
        msg.setTime(now);

        if (isAdmin) {
            handleAdminMessage(msg, now);
        } else {
            String email = (String) wsSession.getUserProperties().get("email");
            msg.setFrom(email);
            handleCustomerMessage(msg, email, now);
        }
    }

    // ────────────────────────────────────────────────────────────────────
    //  KHÁCH → ADMIN/NHÂN VIÊN
    // ────────────────────────────────────────────────────────────────────
    private void handleCustomerMessage(ChatMessage msg, String email, String now) {
        // Lưu DB — kèm loại tin nhắn
        TinNhan tn = new TinNhan(email, "ADMIN", msg.getText());
        tn.setLoai(msg.getLoai() != null && !msg.getLoai().isEmpty() ? msg.getLoai() : "TEXT");
        dao.insert(tn);

        // Gửi lại cho chính khách (confirm)
        String khachPayload = buildPayload("CUSTOMER", email, msg.getText(), now, msg.getLoai());
        sendToKhach(email, khachPayload);

        // Broadcast tới tất cả admin/nhân viên đang online
        String payload = buildPayload("CUSTOMER", email, msg.getText(), now, msg.getLoai());
        broadcastToAdmin(payload);
    }

    // ────────────────────────────────────────────────────────────────────
    //  ADMIN/NHÂN VIÊN → KHÁCH
    // ────────────────────────────────────────────────────────────────────
    private void handleAdminMessage(ChatMessage msg, String now) {
        String targetEmail = msg.getFrom();

        // Lưu DB
        TinNhan tn = new TinNhan("ADMIN", targetEmail, msg.getText());
        tn.setLoai("TEXT");
        dao.insert(tn);

        // Gửi đến khách (nếu đang online)
        String payload = buildPayload("ADMIN", "ADMIN", msg.getText(), now, "TEXT");
        sendToKhach(targetEmail, payload);

        // Echo lại cho tất cả admin/nhân viên
        String adminPayload = buildPayload("ADMIN_ECHO", targetEmail, msg.getText(), now, "TEXT");
        broadcastToAdmin(adminPayload);
    }

    // ────────────────────────────────────────────────────────────────────
    //  ĐÓNG KẾT NỐI
    // ────────────────────────────────────────────────────────────────────
    @OnClose
    public void onClose(Session wsSession) {
        boolean isAdmin = Boolean.TRUE.equals(wsSession.getUserProperties().get("isAdmin"));
        if (isAdmin) {
            ADMIN_SESSIONS.remove(wsSession.getId());
        } else {
            String email = (String) wsSession.getUserProperties().get("email");
            if (email != null) KHACH_SESSIONS.remove(email);
        }
    }

    @OnError
    public void onError(Session wsSession, Throwable t) {
        t.printStackTrace();
        onClose(wsSession);
    }

    // ────────────────────────────────────────────────────────────────────
    //  HELPERS
    // ────────────────────────────────────────────────────────────────────
    private void sendToKhach(String email, String json) {
        Session s = KHACH_SESSIONS.get(email);
        if (s != null && s.isOpen()) {
            try { s.getBasicRemote().sendText(json); } catch (IOException ignored) {}
        }
    }

    private void broadcastToAdmin(String json) {
        for (Session s : ADMIN_SESSIONS.values()) {
            if (s.isOpen()) {
                try { s.getBasicRemote().sendText(json); } catch (IOException ignored) {}
            }
        }
    }

    private String buildPayload(String type, String from, String text, String time, String loai) {
        if (loai == null) loai = "TEXT";
        // ORDER_CARD / COMPLAINT_CARD: text là JSON thuần — nhúng thẳng, không wrap trong string
        if ("ORDER_CARD".equals(loai) || "COMPLAINT_CARD".equals(loai)) {
            return "{\"type\":\"" + escJson(type) + "\","
                 + "\"from\":\"" + escJson(from) + "\","
                 + "\"text\":" + text + ","
                 + "\"time\":\"" + escJson(time) + "\","
                 + "\"loai\":\"" + loai + "\"}";
        }
        ChatMessage m = new ChatMessage(type, from, text, time);
        m.setLoai(loai);
        return m.toJson();
    }

    private String escJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private void closeQuietly(Session s) {
        try { s.close(); } catch (IOException ignored) {}
    }
}
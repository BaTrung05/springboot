package com.savora.datdoan.entity;

/**
 * Đối tượng trung gian để serialize/deserialize JSON qua WebSocket.
 * Không cần lưu DB — chỉ dùng để truyền message.
 */
public class ChatMessage {

    /** "CUSTOMER" hoặc "ADMIN" */
    private String type;

    /** Email của khách hàng (admin dùng "ADMIN") */
    private String from;

    /** Nội dung tin nhắn */
    private String text;

    /** HH:mm — server điền vào khi broadcast */
    private String time;

    /** "TEXT" hoặc "ORDER_CARD" hoặc "COMPLAINT_CARD" */
    private String loai;

    public ChatMessage() {}

    public ChatMessage(String type, String from, String text, String time) {
        this.type = type;
        this.from = from;
        this.text = text;
        this.time = time;
        this.loai = "TEXT";
    }

    public String getType() { return type; }
    public void   setType(String v) { this.type = v; }

    public String getFrom() { return from; }
    public void   setFrom(String v) { this.from = v; }

    public String getText() { return text; }
    public void   setText(String v) { this.text = v; }

    public String getTime() { return time; }
    public void   setTime(String v) { this.time = v; }

    public String getLoai() { return loai; }
    public void   setLoai(String v) { this.loai = v; }

    /** Tạo JSON thủ công — không cần thư viện ngoài */
    public String toJson() {
        return String.format(
            "{\"type\":\"%s\",\"from\":\"%s\",\"text\":\"%s\",\"time\":\"%s\",\"loai\":\"%s\"}",
            esc(type), esc(from), esc(text), esc(time), esc(loai != null ? loai : "TEXT")
        );
    }

    /** Parse JSON tối giản từ client */
    public static ChatMessage fromJson(String json) {
        ChatMessage m = new ChatMessage();
        m.setType(extractString(json, "type"));
        m.setFrom(extractString(json, "from"));
        m.setTime(extractString(json, "time"));
        // Đọc loai từ CUỐI JSON để tránh bắt nhầm "loaiVanDe" bên trong text object
        String loai = extractStringFromEnd(json, "loai");
        m.setLoai(loai != null && !loai.isEmpty() ? loai : "TEXT");
        // Đọc "text" sau khi biết loai — ORDER_CARD/COMPLAINT_CARD text là JSON object
        m.setText(extractText(json, m.getLoai()));
        return m;
    }

    /**
     * Tìm field string từ CUỐI chuỗi JSON — tránh bắt nhầm field trùng tên bên trong object lồng nhau
     */
    private static String extractStringFromEnd(String json, String key) {
        String k = "\"" + key + "\":\"";
        int s = json.lastIndexOf(k);
        if (s < 0) return "";
        s += k.length();
        StringBuilder sb = new StringBuilder();
        while (s < json.length()) {
            char c = json.charAt(s);
            if (c == '\\' && s + 1 < json.length()) {
                char next = json.charAt(s + 1);
                if (next == '"')  { sb.append('"');  s += 2; continue; }
                if (next == 'n')  { sb.append('\n'); s += 2; continue; }
                if (next == '\\') { sb.append('\\'); s += 2; continue; }
                if (next == 'r')  {                  s += 2; continue; }
                sb.append(c); s++; continue;
            }
            if (c == '"') break;
            sb.append(c); s++;
        }
        return sb.toString();
    }

    /**
     * Trích xuất field "text":
     * - Nếu value bắt đầu bằng { hoặc [ : là JSON object/array thuần, trả nguyên chuỗi
     * - Nếu value bắt đầu bằng " : là string, unescape rồi trả về
     */
    private static String extractText(String json, String loai) {
        String key = "\"text\":";
        int pos = json.indexOf(key);
        if (pos < 0) return "";
        int start = pos + key.length();
        while (start < json.length() && json.charAt(start) == ' ') start++;
        if (start >= json.length()) return "";

        char first = json.charAt(start);

        if (first == '{' || first == '[') {
            // JSON object/array — đếm ngoặc để lấy đúng phạm vi
            int depth = 0;
            int i = start;
            for (; i < json.length(); i++) {
                char c = json.charAt(i);
                if (c == '{' || c == '[') depth++;
                else if (c == '}' || c == ']') {
                    depth--;
                    if (depth == 0) { i++; break; }
                }
            }
            return json.substring(start, i);
        } else if (first == '"') {
            // String thông thường — xử lý escaped chars
            int s = start + 1;
            StringBuilder sb = new StringBuilder();
            while (s < json.length()) {
                char c = json.charAt(s);
                if (c == '\\' && s + 1 < json.length()) {
                    char next = json.charAt(s + 1);
                    if (next == '"')  { sb.append('"');  s += 2; continue; }
                    if (next == 'n')  { sb.append('\n'); s += 2; continue; }
                    if (next == '\\') { sb.append('\\'); s += 2; continue; }
                    if (next == 'r')  {                  s += 2; continue; }
                    sb.append(c); s++; continue;
                }
                if (c == '"') break;
                sb.append(c); s++;
            }
            return sb.toString();
        }
        return "";
    }

    /**
     * Trích xuất field dạng string: "key":"value" — xử lý escaped chars đúng cách
     */
    private static String extractString(String json, String key) {
        String k = "\"" + key + "\":\"";
        int s = json.indexOf(k);
        if (s < 0) return "";
        s += k.length();
        StringBuilder sb = new StringBuilder();
        while (s < json.length()) {
            char c = json.charAt(s);
            if (c == '\\' && s + 1 < json.length()) {
                char next = json.charAt(s + 1);
                if (next == '"')  { sb.append('"');  s += 2; continue; }
                if (next == 'n')  { sb.append('\n'); s += 2; continue; }
                if (next == '\\') { sb.append('\\'); s += 2; continue; }
                if (next == 'r')  {                  s += 2; continue; }
                sb.append(c); s++; continue;
            }
            if (c == '"') break;
            sb.append(c); s++;
        }
        return sb.toString();
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}

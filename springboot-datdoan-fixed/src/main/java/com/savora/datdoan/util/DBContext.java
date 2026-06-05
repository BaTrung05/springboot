package com.savora.datdoan.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * Cung cấp kết nối JDBC cho cả Spring-managed beans (@Autowired)
 * và non-Spring code (Servlet dùng new DBContext()).
 */
@Component
public class DBContext {

    private static String STATIC_URL;
    private static String STATIC_USER;
    private static String STATIC_PASS;

    static {
        // Đọc từ application.properties khi class được load lần đầu
        try (InputStream is = DBContext.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                STATIC_URL  = props.getProperty("spring.datasource.url");
                STATIC_USER = props.getProperty("spring.datasource.username", "root");
                STATIC_PASS = props.getProperty("spring.datasource.password", "");
            }
        } catch (Exception e) {
            System.err.println("[DBContext] Không đọc được application.properties: " + e.getMessage());
        }
    }

    // Spring inject vào — override static values (chạy sau static block)
    @Value("${spring.datasource.url}")
    public void setUrl(String url) { STATIC_URL = url; }

    @Value("${spring.datasource.username}")
    public void setUser(String user) { STATIC_USER = user; }

    @Value("${spring.datasource.password}")
    public void setPass(String pass) { STATIC_PASS = pass; }

    public Connection getConnection() throws Exception {
        if (STATIC_URL == null)
            throw new IllegalStateException("DBContext: chưa cấu hình datasource URL trong application.properties");
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(STATIC_URL, STATIC_USER, STATIC_PASS);
    }
}

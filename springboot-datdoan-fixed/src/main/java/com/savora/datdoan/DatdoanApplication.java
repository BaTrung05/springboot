package com.savora.datdoan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
@ServletComponentScan(basePackages = "com.savora.datdoan")
public class DatdoanApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(DatdoanApplication.class);
    }

    public static void main(String[] args) {
        freePort(8080);
        SpringApplication.run(DatdoanApplication.class, args);
    }

    private static void freePort(int port) {
        try {
            new ProcessBuilder("cmd", "/c",
                "for /f \"tokens=5\" %a in ('netstat -ano ^| find \":" + port + " \"') do taskkill /F /PID %a")
                .inheritIO().start().waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
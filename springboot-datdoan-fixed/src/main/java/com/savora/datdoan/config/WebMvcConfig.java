package com.savora.datdoan.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${upload.dir:src/main/resources/static/assets/images/}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Chuyển thư mục upload thành absolute path để Spring serve trực tiếp từ disk
        String absPath = java.nio.file.Paths.get(uploadDir)
                            .toAbsolutePath().toString()
                            .replace("\\", "/");
        if (!absPath.endsWith("/")) absPath += "/";

        registry.addResourceHandler("/assets/images/**")
                .addResourceLocations("file:///" + absPath);
    }
}
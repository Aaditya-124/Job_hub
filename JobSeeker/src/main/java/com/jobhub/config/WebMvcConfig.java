package com.jobhub.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    // Absolute base path anchored to the JVM working directory at startup
    public static final String UPLOAD_BASE_DIR = Paths.get(System.getProperty("user.dir"), "uploads").toString();

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Ensure the uploads root folder exists
        File uploadDir = new File(UPLOAD_BASE_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // Normalize to forward slashes and make sure it ends with /
        String uploadPath = uploadDir.getAbsolutePath().replace("\\", "/");
        if (!uploadPath.endsWith("/")) {
            uploadPath += "/";
        }

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath);
    }
}

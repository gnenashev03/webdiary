package ru.ssau.web.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String uploadDir;

    public WebConfig(@Value("${file.upload-dir:./uploads}") String uploadDir) {
        // Нормализуем путь: убираем "./" и гарантируем "/" в конце
        this.uploadDir = uploadDir
                .replaceFirst("^\\./", "")
                .replaceAll("/+$", "") + "/";
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        System.out.println(" Serving uploads from: file:" + uploadDir); // ← для отладки

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir);
    }
}
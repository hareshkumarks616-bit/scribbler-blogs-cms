package org.hareshkumar.SpringBlog.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        
        // 1. Get the absolute path to your profiles folder
        Path uploadDir = Paths.get("./src/main/resources/static/images/profiles");
        String uploadPath = uploadDir.toFile().getAbsolutePath();

        // 2. Map the URL to that exact absolute folder path
        registry.addResourceHandler("/images/profiles/**")
                .addResourceLocations("file:/" + uploadPath + "/");
    }
}
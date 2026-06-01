package com.catchdoll.server.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final String UPLOAD_PATH = System.getProperty("user.dir") + File.separator + "uploads";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve static files from resources/static/
        String staticPath = System.getProperty("user.dir") + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "static";
        registry.addResourceHandler("/static/**")
                .addResourceLocations("file:" + staticPath + File.separator, "classpath:/static/");
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + UPLOAD_PATH + File.separator);
    }
}

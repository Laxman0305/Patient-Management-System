package com.hospital.patient.config;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final String[] allowedOriginPatterns;

    public WebConfig(@Value("${cors.allowed-origins:http://localhost:5173}") String allowedOrigins) {
        String raw = (allowedOrigins == null || allowedOrigins.isBlank())
                ? "http://localhost:5173"
                : allowedOrigins;
        this.allowedOriginPatterns = Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> s.replaceAll("/+$", ""))
                .map(s -> ("*".equals(s) || s.startsWith("http://") || s.startsWith("https://")) ? s : "https://" + s)
                .toArray(String[]::new);
    }

    @Override
    public void addCorsMappings(CorsRegistry r) {
        r.addMapping("/**")
                .allowedOriginPatterns(allowedOriginPatterns)
                .allowedMethods("*")
                .allowedHeaders("*");
    }
}

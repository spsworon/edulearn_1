package com.edulearn.edulearn.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Normally the frontend is opened from http://localhost:8080 (served by
 * Spring Boot itself), so nothing special is needed.
 *
 * This CORS setting only matters if you open the HTML files with the
 * VS Code "Live Server" extension (port 5500). It allows those pages
 * to call the API on port 8080 and keep the login cookie.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5500", "http://127.0.0.1:5500")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowCredentials(true);
    }
}

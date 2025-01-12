package it.unisa.nc30.EasyClean.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {


    @Override
    public void addCorsMappings(CorsRegistry registry) {

        registry.addMapping("https://localhost:8443/stripe/webhook")
                .allowedOrigins("*") // Allow all origins (not recommended for production)
                .allowedMethods("POST")
                .allowedHeaders("*")
                .allowCredentials(false); // Disable credentials for the webhook endpoint

        registry.addMapping("/**")
                .allowedOrigins("https://localhost:5173", "")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);

    }
}
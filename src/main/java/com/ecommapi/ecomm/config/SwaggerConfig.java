package com.ecommapi.ecomm.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import java.util.List;

@Configuration
public class SwaggerConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/swagger-ui.html", "/swagger-ui/**", "/v3/**", "/v3/api-docs/**")
                .addResourceLocations("classpath:/META-INF/resources/", "classpath:/resources/", 
                                    "classpath:/static/", "classpath:/public/");
    }

    @Bean
    public OpenAPI customOpenAPI() {
        Contact contact = new Contact()
                .name("E-Commerce API Support")
                .email("support@ecommerce-api.com")
                .url("https://www.ecommerce-api.com");

        License license = new License()
                .name("Apache 2.0")
                .url("https://www.apache.org/licenses/LICENSE-2.0.html");

        Info info = new Info()
                .title("E-Commerce REST API")
                .description("Comprehensive REST API for daily e-commerce application with MySQL database. " +
                        "This API provides complete functionality for managing users, products, categories, " +
                        "shopping carts, and orders. Includes user authentication, product management, " +
                        "shopping cart operations, and order processing with multiple status tracking.")
                .version("1.0.0")
                .contact(contact)
                .license(license)
                .summary("Complete E-Commerce API Solution");

        Server devServer = new Server()
                .url("http://localhost:8080")
                .description("Development Server");

        Server prodServer = new Server()
                .url("https://api.ecommerce-api.com")
                .description("Production Server");

        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer, prodServer));
    }
}

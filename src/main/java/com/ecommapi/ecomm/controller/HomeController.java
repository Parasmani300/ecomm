package com.ecommapi.ecomm.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "API Information", description = "General API information and health check endpoints")
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HomeController {

    @Operation(summary = "Health check", description = "Checks if the API is running and available")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "API is healthy and running")
    })
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "E-Commerce API is running");
        response.put("version", "1.0.0");
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get API information", description = "Retrieves detailed information about the API including version and available endpoints")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "API information retrieved successfully")
    })
    @GetMapping("/info")
    public ResponseEntity<?> apiInfo() {
        Map<String, Object> response = new HashMap<>();
        response.put("title", "E-Commerce API");
        response.put("version", "1.0.0");
        response.put("description", "RESTful API for e-commerce application with MySQL database");
        response.put("endpoints", new HashMap<String, String>() {{
            put("Users", "/api/users");
            put("Categories", "/api/categories");
            put("Products", "/api/products");
            put("Cart", "/api/cart");
            put("Orders", "/api/orders");
        }});
        return ResponseEntity.ok(response);
    }
}

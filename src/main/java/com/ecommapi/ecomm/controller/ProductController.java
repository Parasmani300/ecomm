package com.ecommapi.ecomm.controller;

import com.ecommapi.ecomm.dto.ProductDTO;
import com.ecommapi.ecomm.entity.Category;
import com.ecommapi.ecomm.entity.Product;
import com.ecommapi.ecomm.repository.CategoryRepository;
import com.ecommapi.ecomm.repository.ProductRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Tag(name = "Product Management", description = "APIs for managing products, inventory, and product catalog")
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Operation(summary = "Create a new product", description = "Creates a new product with inventory and category information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Product created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or category not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<?> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        try {
            Optional<Category> category = categoryRepository.findById(productDTO.getCategoryId());
            if (category.isEmpty()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("message", "Category not found");
                }});
            }

            Product product = new Product();
            product.setName(productDTO.getName());
            product.setDescription(productDTO.getDescription());
            product.setPrice(productDTO.getPrice());
            product.setStockQuantity(productDTO.getStockQuantity());
            product.setSku(productDTO.getSku());
            product.setImageUrl(productDTO.getImageUrl());
            product.setIsActive(productDTO.getIsActive());
            product.setCategory(category.get());

            Product savedProduct = productRepository.save(product);
            return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedProduct));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error creating product: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get all products", description = "Retrieves a complete list of all products in the catalog")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<?> getAllProducts() {
        try {
            List<Product> products = productRepository.findAll();
            return ResponseEntity.ok(products.stream().map(this::convertToDTO).toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving products: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get product by ID", description = "Retrieves detailed information for a specific product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@Parameter(description = "Product ID") @PathVariable Long id) {
        try {
            Optional<Product> product = productRepository.findById(id);
            if (product.isPresent()) {
                return ResponseEntity.ok(convertToDTO(product.get()));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Product not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving product: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get product by SKU", description = "Retrieves product information using the product SKU (Stock Keeping Unit)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/sku/{sku}")
    public ResponseEntity<?> getProductBySku(@Parameter(description = "Product SKU") @PathVariable String sku) {
        try {
            Optional<Product> product = productRepository.findBySku(sku);
            if (product.isPresent()) {
                return ResponseEntity.ok(convertToDTO(product.get()));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Product not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving product: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Search products by name", description = "Searches for products using a partial name match (case-insensitive)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results returned"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/search/{name}")
    public ResponseEntity<?> searchProducts(@Parameter(description = "Product name search term") @PathVariable String name) {
        try {
            List<Product> products = productRepository.findByNameContainingIgnoreCase(name);
            return ResponseEntity.ok(products.stream().map(this::convertToDTO).toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error searching products: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get products by category", description = "Retrieves all products belonging to a specific category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Category not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<?> getProductsByCategory(@Parameter(description = "Category ID") @PathVariable Long categoryId) {
        try {
            Optional<Category> category = categoryRepository.findById(categoryId);
            if (category.isEmpty()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("message", "Category not found");
                }});
            }

            List<Product> products = productRepository.findByCategory(category.get());
            return ResponseEntity.ok(products.stream().map(this::convertToDTO).toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving products: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get active products", description = "Retrieves all products that are currently active and available for sale")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Active products retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/active/all")
    public ResponseEntity<?> getActiveProducts() {
        try {
            List<Product> products = productRepository.findByIsActiveTrue();
            return ResponseEntity.ok(products.stream().map(this::convertToDTO).toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving products: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Update product", description = "Updates product information including price, inventory, and status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product updated successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @Parameter(description = "Product ID") @PathVariable Long id,
            @RequestBody ProductDTO productDTO) {
        try {
            Optional<Product> productOpt = productRepository.findById(id);
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                if (productDTO.getName() != null) product.setName(productDTO.getName());
                if (productDTO.getDescription() != null) product.setDescription(productDTO.getDescription());
                if (productDTO.getPrice() != null) product.setPrice(productDTO.getPrice());
                if (productDTO.getStockQuantity() != null) product.setStockQuantity(productDTO.getStockQuantity());
                if (productDTO.getSku() != null) product.setSku(productDTO.getSku());
                if (productDTO.getImageUrl() != null) product.setImageUrl(productDTO.getImageUrl());
                if (productDTO.getIsActive() != null) product.setIsActive(productDTO.getIsActive());

                Product updatedProduct = productRepository.save(product);
                return ResponseEntity.ok(convertToDTO(updatedProduct));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Product not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error updating product: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Delete product", description = "Permanently deletes a product from the catalog")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@Parameter(description = "Product ID") @PathVariable Long id) {
        try {
            if (productRepository.existsById(id)) {
                productRepository.deleteById(id);
                return ResponseEntity.ok(new HashMap<String, String>() {{
                    put("message", "Product deleted successfully");
                }});
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Product not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error deleting product: " + e.getMessage());
                    }});
        }
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setSku(product.getSku());
        dto.setImageUrl(product.getImageUrl());
        dto.setIsActive(product.getIsActive());
        dto.setCategoryId(product.getCategory().getId());
        dto.setCategoryName(product.getCategory().getName());
        return dto;
    }
}

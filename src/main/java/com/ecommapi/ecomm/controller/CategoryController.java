package com.ecommapi.ecomm.controller;

import com.ecommapi.ecomm.dto.CategoryDTO;
import com.ecommapi.ecomm.entity.Category;
import com.ecommapi.ecomm.repository.CategoryRepository;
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

@Tag(name = "Category Management", description = "APIs for managing product categories")
@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Operation(summary = "Create a new category", description = "Creates a new product category with a unique name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Category created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or category already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<?> createCategory(@Valid @RequestBody CategoryDTO categoryDTO) {
        try {
            if (categoryRepository.findByName(categoryDTO.getName()).isPresent()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("message", "Category already exists");
                }});
            }

            Category category = new Category(categoryDTO.getName(), categoryDTO.getDescription());
            Category savedCategory = categoryRepository.save(category);
            return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedCategory));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error creating category: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get all categories", description = "Retrieves a list of all product categories")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categories retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<?> getAllCategories() {
        try {
            List<Category> categories = categoryRepository.findAll();
            return ResponseEntity.ok(categories.stream().map(this::convertToDTO).toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving categories: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get category by ID", description = "Retrieves a specific category by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Category found"),
            @ApiResponse(responseCode = "404", description = "Category not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getCategoryById(@Parameter(description = "Category ID") @PathVariable Long id) {
        try {
            Optional<Category> category = categoryRepository.findById(id);
            if (category.isPresent()) {
                return ResponseEntity.ok(convertToDTO(category.get()));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Category not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving category: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get category by name", description = "Retrieves a specific category by its name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Category found"),
            @ApiResponse(responseCode = "404", description = "Category not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/name/{name}")
    public ResponseEntity<?> getCategoryByName(@Parameter(description = "Category name") @PathVariable String name) {
        try {
            Optional<Category> category = categoryRepository.findByName(name);
            if (category.isPresent()) {
                return ResponseEntity.ok(convertToDTO(category.get()));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Category not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving category: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Search categories by name", description = "Searches for categories by partial name match")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results returned"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/search/{name}")
    public ResponseEntity<?> searchCategories(@Parameter(description = "Search term") @PathVariable String name) {
        try {
            List<Category> categories = categoryRepository.findByNameContainingIgnoreCase(name);
            return ResponseEntity.ok(categories.stream().map(this::convertToDTO).toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error searching categories: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Update category", description = "Updates category information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Category updated successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(
            @Parameter(description = "Category ID") @PathVariable Long id,
            @RequestBody CategoryDTO categoryDTO) {
        try {
            Optional<Category> categoryOpt = categoryRepository.findById(id);
            if (categoryOpt.isPresent()) {
                Category category = categoryOpt.get();
                if (categoryDTO.getName() != null) category.setName(categoryDTO.getName());
                if (categoryDTO.getDescription() != null) category.setDescription(categoryDTO.getDescription());

                Category updatedCategory = categoryRepository.save(category);
                return ResponseEntity.ok(convertToDTO(updatedCategory));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Category not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error updating category: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Delete category", description = "Deletes a category. Products in this category must be reassigned first.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Category deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@Parameter(description = "Category ID") @PathVariable Long id) {
        try {
            if (categoryRepository.existsById(id)) {
                categoryRepository.deleteById(id);
                return ResponseEntity.ok(new HashMap<String, String>() {{
                    put("message", "Category deleted successfully");
                }});
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Category not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error deleting category: " + e.getMessage());
                    }});
        }
    }

    private CategoryDTO convertToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        return dto;
    }
}

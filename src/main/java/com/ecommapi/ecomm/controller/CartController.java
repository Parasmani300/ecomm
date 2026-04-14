package com.ecommapi.ecomm.controller;

import com.ecommapi.ecomm.dto.CartDTO;
import com.ecommapi.ecomm.dto.CartItemDTO;
import com.ecommapi.ecomm.entity.Cart;
import com.ecommapi.ecomm.entity.CartItem;
import com.ecommapi.ecomm.entity.Product;
import com.ecommapi.ecomm.entity.User;
import com.ecommapi.ecomm.repository.CartRepository;
import com.ecommapi.ecomm.repository.CartItemRepository;
import com.ecommapi.ecomm.repository.ProductRepository;
import com.ecommapi.ecomm.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Tag(name = "Shopping Cart", description = "APIs for managing shopping cart and cart operations")
@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Operation(summary = "Get user's cart", description = "Retrieves the shopping cart for a specific user with all items and total price")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Cart not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getCartByUserId(@Parameter(description = "User ID") @PathVariable Long userId) {
        try {
            Optional<Cart> cart = cartRepository.findByUserId(userId);
            if (cart.isPresent()) {
                return ResponseEntity.ok(convertToDTO(cart.get()));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Cart not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving cart: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Add item to cart", description = "Adds a product to the user's shopping cart. If product already exists, quantity is increased.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item added to cart successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request or insufficient stock"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/add/{userId}")
    public ResponseEntity<?> addToCart(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @RequestBody CartItemDTO cartItemDTO) {
        try {
            Optional<User> user = userRepository.findById(userId);
            if (user.isEmpty()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("message", "User not found");
                }});
            }

            Optional<Product> product = productRepository.findById(cartItemDTO.getProductId());
            if (product.isEmpty()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("message", "Product not found");
                }});
            }

            if (product.get().getStockQuantity() < cartItemDTO.getQuantity()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("message", "Insufficient stock");
                }});
            }

            Cart cart = cartRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        Cart newCart = new Cart(user.get());
                        return cartRepository.save(newCart);
                    });

            Optional<CartItem> existingItem = cartItemRepository.findByCartAndProduct(cart, product.get());
            if (existingItem.isPresent()) {
                CartItem item = existingItem.get();
                item.setQuantity(item.getQuantity() + cartItemDTO.getQuantity());
                cartItemRepository.save(item);
            } else {
                CartItem newItem = new CartItem(cart, product.get(), cartItemDTO.getQuantity());
                cartItemRepository.save(newItem);
            }

            updateCartTotal(cart);
            cart = cartRepository.findById(cart.getId()).get();
            return ResponseEntity.ok(convertToDTO(cart));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error adding to cart: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Update cart item quantity", description = "Updates the quantity of a specific product in the user's cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart item updated successfully"),
            @ApiResponse(responseCode = "404", description = "Cart or item not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/update/{userId}/{productId}")
    public ResponseEntity<?> updateCartItem(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Parameter(description = "New quantity") @RequestParam Integer quantity) {
        try {
            Optional<Cart> cart = cartRepository.findByUserId(userId);
            if (cart.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new HashMap<String, String>() {{
                            put("message", "Cart not found");
                        }});
            }

            Optional<Product> product = productRepository.findById(productId);
            if (product.isEmpty()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("message", "Product not found");
                }});
            }

            Optional<CartItem> cartItem = cartItemRepository.findByCartAndProduct(cart.get(), product.get());
            if (cartItem.isPresent()) {
                cartItem.get().setQuantity(quantity);
                cartItemRepository.save(cartItem.get());
                updateCartTotal(cart.get());
                cart = cartRepository.findById(cart.get().getId());
                return ResponseEntity.ok(convertToDTO(cart.get()));
            }

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Cart item not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error updating cart: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Remove item from cart", description = "Removes a specific product from the user's shopping cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item removed successfully"),
            @ApiResponse(responseCode = "404", description = "Cart or item not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/remove/{userId}/{productId}")
    public ResponseEntity<?> removeFromCart(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Product ID") @PathVariable Long productId) {
        try {
            Optional<Cart> cart = cartRepository.findByUserId(userId);
            if (cart.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new HashMap<String, String>() {{
                            put("message", "Cart not found");
                        }});
            }

            Optional<Product> product = productRepository.findById(productId);
            if (product.isEmpty()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("message", "Product not found");
                }});
            }

            cartItemRepository.deleteByCartAndProduct(cart.get(), product.get());
            updateCartTotal(cart.get());
            cart = cartRepository.findById(cart.get().getId());
            return ResponseEntity.ok(convertToDTO(cart.get()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error removing from cart: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Clear entire cart", description = "Removes all items from the user's shopping cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart cleared successfully"),
            @ApiResponse(responseCode = "404", description = "Cart not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<?> clearCart(@Parameter(description = "User ID") @PathVariable Long userId) {
        try {
            Optional<Cart> cart = cartRepository.findByUserId(userId);
            if (cart.isPresent()) {
                cart.get().getCartItems().clear();
                cart.get().setTotalPrice(BigDecimal.ZERO);
                cartRepository.save(cart.get());
                return ResponseEntity.ok(new HashMap<String, String>() {{
                    put("message", "Cart cleared successfully");
                }});
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Cart not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error clearing cart: " + e.getMessage());
                    }});
        }
    }

    private void updateCartTotal(Cart cart) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart.getCartItems()) {
            BigDecimal itemTotal = item.getPricePerUnit().multiply(new BigDecimal(item.getQuantity()));
            total = total.add(itemTotal);
        }
        cart.setTotalPrice(total);
        cartRepository.save(cart);
    }

    private CartDTO convertToDTO(Cart cart) {
        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());
        dto.setUserId(cart.getUser().getId());
        dto.setTotalPrice(cart.getTotalPrice());
        dto.setCartItems(cart.getCartItems().stream().map(this::convertItemToDTO).toList());
        return dto;
    }

    private CartItemDTO convertItemToDTO(CartItem cartItem) {
        CartItemDTO dto = new CartItemDTO();
        dto.setId(cartItem.getId());
        dto.setProductId(cartItem.getProduct().getId());
        dto.setProductName(cartItem.getProduct().getName());
        dto.setQuantity(cartItem.getQuantity());
        dto.setPricePerUnit(cartItem.getPricePerUnit());
        dto.setSubtotal(cartItem.getPricePerUnit().multiply(new BigDecimal(cartItem.getQuantity())));
        return dto;
    }
}

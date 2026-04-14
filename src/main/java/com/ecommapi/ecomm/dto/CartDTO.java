package com.ecommapi.ecomm.dto;

import java.math.BigDecimal;
import java.util.List;

public class CartDTO {
    private Long id;
    private Long userId;
    private BigDecimal totalPrice;
    private List<CartItemDTO> cartItems;

    public CartDTO() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public List<CartItemDTO> getCartItems() { return cartItems; }
    public void setCartItems(List<CartItemDTO> cartItems) { this.cartItems = cartItems; }
}

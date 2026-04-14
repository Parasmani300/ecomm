package com.ecommapi.ecomm.controller;

import com.ecommapi.ecomm.dto.OrderDTO;
import com.ecommapi.ecomm.dto.OrderItemDTO;
import com.ecommapi.ecomm.entity.*;
import com.ecommapi.ecomm.repository.*;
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
import java.time.LocalDateTime;
import java.util.*;

@Tag(name = "Order Management", description = "APIs for managing orders, checkout, and order tracking")
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Operation(summary = "Create order from cart (Checkout)", description = "Converts user's shopping cart into an order and creates an order record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request or empty cart"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/checkout/{userId}")
    public ResponseEntity<?> checkoutCart(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @RequestBody OrderDTO orderDTO) {
        try {
            Optional<User> user = userRepository.findById(userId);
            if (user.isEmpty()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("message", "User not found");
                }});
            }

            Optional<Cart> cart = cartRepository.findByUserId(userId);
            if (cart.isEmpty() || cart.get().getCartItems().isEmpty()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("message", "Cart is empty");
                }});
            }

            String orderNumber = "ORD-" + System.currentTimeMillis();
            Order order = new Order(user.get(), cart.get().getTotalPrice(), orderNumber);
            order.setStatus(Order.OrderStatus.PENDING);
            order.setShippingAddress(orderDTO.getShippingAddress());
            order.setBillingAddress(orderDTO.getBillingAddress());
            order.setShippingMethod(orderDTO.getShippingMethod());

            Order savedOrder = orderRepository.save(order);

            // Add items from cart to order
            for (CartItem cartItem : cart.get().getCartItems()) {
                OrderItem orderItem = new OrderItem(
                        savedOrder,
                        cartItem.getProduct(),
                        cartItem.getQuantity(),
                        cartItem.getPricePerUnit()
                );
                orderItemRepository.save(orderItem);
            }

            // Clear cart
            cartItemRepository.deleteAll(cart.get().getCartItems());
            cart.get().setTotalPrice(BigDecimal.ZERO);
            cartRepository.save(cart.get());

            return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedOrder));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error creating order: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get all orders", description = "Retrieves a list of all orders in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        try {
            List<Order> orders = orderRepository.findAll();
            return ResponseEntity.ok(orders.stream().map(this::convertToDTO).toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving orders: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get order by ID", description = "Retrieves detailed information for a specific order including all items")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@Parameter(description = "Order ID") @PathVariable Long id) {
        try {
            Optional<Order> order = orderRepository.findById(id);
            if (order.isPresent()) {
                return ResponseEntity.ok(convertToDTO(order.get()));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Order not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving order: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get order by order number", description = "Retrieves an order using its unique order number")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<?> getOrderByNumber(@Parameter(description = "Order number") @PathVariable String orderNumber) {
        try {
            Optional<Order> order = orderRepository.findByOrderNumber(orderNumber);
            if (order.isPresent()) {
                return ResponseEntity.ok(convertToDTO(order.get()));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<String, String>() {{
                        put("message", "Order not found");
                    }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving order: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get user's orders", description = "Retrieves all orders placed by a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getOrdersByUserId(@Parameter(description = "User ID") @PathVariable Long userId) {
        try {
            List<Order> orders = orderRepository.findByUserId(userId);
            return ResponseEntity.ok(orders.stream().map(this::convertToDTO).toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving orders: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Get orders by status", description = "Retrieves all orders with a specific status (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED, RETURNED)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid order status"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getOrdersByStatus(@Parameter(description = "Order status") @PathVariable String status) {
        try {
            Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            List<Order> orders = orderRepository.findByStatus(orderStatus);
            return ResponseEntity.ok(orders.stream().map(this::convertToDTO).toList());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("message", "Invalid order status");
            }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error retrieving orders: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Update order status", description = "Updates the status of an order (e.g., from PENDING to CONFIRMED, SHIPPED, etc.)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid order status"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(
            @Parameter(description = "Order ID") @PathVariable Long id,
            @Parameter(description = "New order status") @RequestParam String status) {
        try {
            Optional<Order> orderOpt = orderRepository.findById(id);
            if (orderOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new HashMap<String, String>() {{
                            put("message", "Order not found");
                        }});
            }

            Order order = orderOpt.get();
            Order.OrderStatus newStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            order.setStatus(newStatus);

            if (newStatus == Order.OrderStatus.SHIPPED) {
                order.setShippedDate(LocalDateTime.now());
            } else if (newStatus == Order.OrderStatus.DELIVERED) {
                order.setDeliveredDate(LocalDateTime.now());
            }

            Order updatedOrder = orderRepository.save(order);
            return ResponseEntity.ok(convertToDTO(updatedOrder));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("message", "Invalid order status");
            }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error updating order: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Update shipping details", description = "Updates the shipping address, method, and tracking number for an order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Shipping details updated successfully"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/{id}/shipping")
    public ResponseEntity<?> updateShippingDetails(
            @Parameter(description = "Order ID") @PathVariable Long id,
            @RequestBody OrderDTO orderDTO) {
        try {
            Optional<Order> orderOpt = orderRepository.findById(id);
            if (orderOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new HashMap<String, String>() {{
                            put("message", "Order not found");
                        }});
            }

            Order order = orderOpt.get();
            if (orderDTO.getShippingAddress() != null) order.setShippingAddress(orderDTO.getShippingAddress());
            if (orderDTO.getShippingMethod() != null) order.setShippingMethod(orderDTO.getShippingMethod());
            if (orderDTO.getTrackingNumber() != null) order.setTrackingNumber(orderDTO.getTrackingNumber());

            Order updatedOrder = orderRepository.save(order);
            return ResponseEntity.ok(convertToDTO(updatedOrder));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error updating order: " + e.getMessage());
                    }});
        }
    }

    @Operation(summary = "Cancel order", description = "Cancels an order. Only pending or processing orders can be cancelled.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order cancelled successfully"),
            @ApiResponse(responseCode = "400", description = "Cannot cancel shipped or delivered orders"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@Parameter(description = "Order ID") @PathVariable Long id) {
        try {
            Optional<Order> orderOpt = orderRepository.findById(id);
            if (orderOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new HashMap<String, String>() {{
                            put("message", "Order not found");
                        }});
            }

            Order order = orderOpt.get();
            if (order.getStatus() == Order.OrderStatus.DELIVERED || order.getStatus() == Order.OrderStatus.SHIPPED) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("message", "Cannot cancel shipped or delivered orders");
                }});
            }

            order.setStatus(Order.OrderStatus.CANCELLED);
            Order updatedOrder = orderRepository.save(order);
            return ResponseEntity.ok(convertToDTO(updatedOrder));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HashMap<String, String>() {{
                        put("message", "Error cancelling order: " + e.getMessage());
                    }});
        }
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUser().getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setStatus(order.getStatus().toString());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setShippingAddress(order.getShippingAddress());
        dto.setBillingAddress(order.getBillingAddress());
        dto.setShippingMethod(order.getShippingMethod());
        dto.setTrackingNumber(order.getTrackingNumber());
        dto.setOrderDate(order.getOrderDate());
        dto.setShippedDate(order.getShippedDate());
        dto.setDeliveredDate(order.getDeliveredDate());
        dto.setOrderItems(order.getOrderItems().stream().map(this::convertItemToDTO).toList());
        return dto;
    }

    private OrderItemDTO convertItemToDTO(OrderItem orderItem) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(orderItem.getId());
        dto.setProductId(orderItem.getProduct().getId());
        dto.setProductName(orderItem.getProduct().getName());
        dto.setQuantity(orderItem.getQuantity());
        dto.setPriceAtPurchase(orderItem.getPriceAtPurchase());
        dto.setSubtotal(orderItem.getSubtotal());
        return dto;
    }
}

package com.ecommapi.ecomm.repository;

import com.ecommapi.ecomm.entity.CartItem;
import com.ecommapi.ecomm.entity.Cart;
import com.ecommapi.ecomm.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
    List<CartItem> findByCart(Cart cart);
    void deleteByCartAndProduct(Cart cart, Product product);
}

package com.ecommapi.ecomm.repository;

import com.ecommapi.ecomm.entity.OrderItem;
import com.ecommapi.ecomm.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrder(Order order);
}

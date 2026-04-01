package com.foodorder.app.repository;

import com.foodorder.app.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    boolean existsByMenuItemId(Long menuItemId);
}

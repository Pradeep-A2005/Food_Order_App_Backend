package com.foodorder.app.repository;

import com.foodorder.app.entity.Order;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"user", "restaurant", "items", "items.menuItem"})
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"user", "restaurant", "items", "items.menuItem"})
    List<Order> findByRestaurantOwnerIdOrderByCreatedAtDesc(Long ownerId);

    @EntityGraph(attributePaths = {"user", "restaurant", "items", "items.menuItem"})
    List<Order> findAllByOrderByCreatedAtDesc();

    boolean existsByRestaurantId(Long restaurantId);

    boolean existsByUserId(Long userId);
}

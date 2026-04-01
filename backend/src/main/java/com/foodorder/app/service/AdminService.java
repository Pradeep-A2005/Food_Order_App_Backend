package com.foodorder.app.service;

import com.foodorder.app.dto.common.AdminDashboardResponse;
import com.foodorder.app.enums.OrderStatus;
import com.foodorder.app.repository.OrderRepository;
import com.foodorder.app.repository.RestaurantRepository;
import com.foodorder.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final OrderRepository orderRepository;

    public AdminDashboardResponse getDashboardSummary() {
        long pendingOrders = orderRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(order -> order.getStatus() == OrderStatus.PENDING)
                .count();

        return AdminDashboardResponse.builder()
                .totalUsers(userRepository.count())
                .totalRestaurants(restaurantRepository.count())
                .totalOrders(orderRepository.count())
                .pendingOrders(pendingOrders)
                .build();
    }
}

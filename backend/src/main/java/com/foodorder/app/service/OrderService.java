package com.foodorder.app.service;

import com.foodorder.app.dto.order.OrderItemRequest;
import com.foodorder.app.dto.order.OrderItemResponse;
import com.foodorder.app.dto.order.OrderResponse;
import com.foodorder.app.dto.order.PlaceOrderRequest;
import com.foodorder.app.dto.order.UpdateOrderStatusRequest;
import com.foodorder.app.entity.MenuItem;
import com.foodorder.app.entity.Order;
import com.foodorder.app.entity.OrderItem;
import com.foodorder.app.entity.Restaurant;
import com.foodorder.app.entity.User;
import com.foodorder.app.enums.OrderStatus;
import com.foodorder.app.enums.Role;
import com.foodorder.app.exception.BadRequestException;
import com.foodorder.app.exception.ResourceNotFoundException;
import com.foodorder.app.exception.UnauthorizedException;
import com.foodorder.app.repository.MenuItemRepository;
import com.foodorder.app.repository.OrderRepository;
import com.foodorder.app.repository.RestaurantRepository;
import com.foodorder.app.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final EmailService emailService;

    @Transactional
    public OrderResponse placeOrder(String userEmail, PlaceOrderRequest request) {
        User user = getUserByEmail(userEmail);
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        Order order = Order.builder()
                .user(user)
                .restaurant(restaurant)
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        for (OrderItemRequest itemRequest : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findByIdAndRestaurantId(itemRequest.getMenuItemId(), restaurant.getId())
                    .orElseThrow(() -> new BadRequestException("Menu item does not belong to the selected restaurant"));

            BigDecimal itemTotal = menuItem.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .menuItem(menuItem)
                    .quantity(itemRequest.getQuantity())
                    .priceAtPurchase(menuItem.getPrice())
                    .build();
            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        logger.info("Order placed successfully. Order id: {}, user: {}", savedOrder.getId(), userEmail);
        emailService.sendOrderPlacedEmail(user.getEmail(), user.getName(), savedOrder.getId());
        return mapToResponse(savedOrder);
    }

    public List<OrderResponse> getUserOrders(String userEmail) {
        User user = getUserByEmail(userEmail);
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId, String userEmail) {
        User user = getUserByEmail(userEmail);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can cancel only your own orders");
        }
        if (!(order.getStatus() == OrderStatus.PENDING || order.getStatus() == OrderStatus.CONFIRMED)) {
            throw new BadRequestException("Only pending or confirmed orders can be cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order updatedOrder = orderRepository.save(order);

        logger.info("Order cancelled. Order id: {}, user: {}", orderId, userEmail);
        emailService.sendOrderCancelledEmail(user.getEmail(), user.getName(), updatedOrder.getId());
        return mapToResponse(updatedOrder);
    }

    public List<OrderResponse> getOwnerOrders(String ownerEmail) {
        User owner = getUserByEmail(ownerEmail);
        return orderRepository.findByRestaurantOwnerIdOrderByCreatedAtDesc(owner.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request, String currentUserEmail) {
        User currentUser = getUserByEmail(currentUserEmail);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (currentUser.getRole() == Role.OWNER
                && !order.getRestaurant().getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can update orders only for your restaurant");
        }
        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new BadRequestException("Completed or cancelled orders cannot be changed");
        }

        order.setStatus(request.getStatus());
        Order updatedOrder = orderRepository.save(order);
        logger.info("Order status updated. Order id: {}, status: {}", orderId, request.getStatus());
        return mapToResponse(updatedOrder);
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userName(order.getUser().getName())
                .restaurantId(order.getRestaurant().getId())
                .restaurantName(order.getRestaurant().getName())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .items(order.getItems().stream().map(this::mapOrderItem).toList())
                .build();
    }

    private OrderItemResponse mapOrderItem(OrderItem orderItem) {
        return OrderItemResponse.builder()
                .id(orderItem.getId())
                .menuItemId(orderItem.getMenuItem().getId())
                .menuItemName(orderItem.getMenuItem().getName())
                .quantity(orderItem.getQuantity())
                .priceAtPurchase(orderItem.getPriceAtPurchase())
                .build();
    }
}

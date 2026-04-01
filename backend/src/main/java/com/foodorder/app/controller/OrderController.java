package com.foodorder.app.controller;

import com.foodorder.app.dto.common.ApiResponse;
import com.foodorder.app.dto.order.OrderResponse;
import com.foodorder.app.dto.order.PlaceOrderRequest;
import com.foodorder.app.dto.order.UpdateOrderStatusRequest;
import com.foodorder.app.service.OrderService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            Principal principal,
            @Valid @RequestBody PlaceOrderRequest request
    ) {
        OrderResponse response = orderService.placeOrder(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order placed successfully", response));
    }

    @GetMapping("/orders/me")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrders(Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                "Orders fetched successfully",
                orderService.getUserOrders(principal.getName())
        ));
    }

    @PutMapping("/orders/{orderId}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@PathVariable Long orderId, Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                "Order cancelled successfully",
                orderService.cancelOrder(orderId, principal.getName())
        ));
    }

    @GetMapping("/owner/orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOwnerOrders(Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                "Restaurant orders fetched successfully",
                orderService.getOwnerOrders(principal.getName())
        ));
    }

    @PutMapping("/owner/orders/{orderId}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOwnerOrderStatus(
            @PathVariable Long orderId,
            Principal principal,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Order status updated successfully",
                orderService.updateOrderStatus(orderId, request, principal.getName())
        ));
    }

    @PutMapping("/admin/orders/{orderId}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateAdminOrderStatus(
            @PathVariable Long orderId,
            Principal principal,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Order status updated successfully",
                orderService.updateOrderStatus(orderId, request, principal.getName())
        ));
    }
}

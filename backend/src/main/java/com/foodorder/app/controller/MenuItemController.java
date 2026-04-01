package com.foodorder.app.controller;

import com.foodorder.app.dto.common.ApiResponse;
import com.foodorder.app.dto.menu.MenuItemRequest;
import com.foodorder.app.dto.menu.MenuItemResponse;
import com.foodorder.app.service.MenuItemService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
public class MenuItemController {

    private final MenuItemService menuItemService;

    @GetMapping("/restaurants/{restaurantId}/menu-items")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> getRestaurantMenu(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Menu items fetched successfully",
                menuItemService.getMenuItemsByRestaurant(restaurantId)
        ));
    }

    @PostMapping("/restaurants/{restaurantId}/menu-items")
    public ResponseEntity<ApiResponse<MenuItemResponse>> createMenuItem(
            @PathVariable Long restaurantId,
            @Valid @RequestBody MenuItemRequest request,
            Principal principal
    ) {
        MenuItemResponse response = menuItemService.createMenuItem(restaurantId, request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Menu item created successfully", response));
    }

    @PutMapping("/menu-items/{menuItemId}")
    public ResponseEntity<ApiResponse<MenuItemResponse>> updateMenuItem(
            @PathVariable Long menuItemId,
            @Valid @RequestBody MenuItemRequest request,
            Principal principal
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Menu item updated successfully",
                menuItemService.updateMenuItem(menuItemId, request, principal.getName())
        ));
    }

    @DeleteMapping("/menu-items/{menuItemId}")
    public ResponseEntity<ApiResponse<Object>> deleteMenuItem(@PathVariable Long menuItemId, Principal principal) {
        menuItemService.deleteMenuItem(menuItemId, principal.getName());
        return ResponseEntity.ok(ApiResponse.success("Menu item deleted successfully", null));
    }
}

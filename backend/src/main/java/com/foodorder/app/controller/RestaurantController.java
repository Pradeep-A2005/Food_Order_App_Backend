package com.foodorder.app.controller;

import com.foodorder.app.dto.common.ApiResponse;
import com.foodorder.app.dto.restaurant.OwnerRestaurantRequest;
import com.foodorder.app.dto.restaurant.RestaurantRequest;
import com.foodorder.app.dto.restaurant.RestaurantResponse;
import com.foodorder.app.service.RestaurantService;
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
public class RestaurantController {

    private final RestaurantService restaurantService;

    @GetMapping("/restaurants")
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getAllRestaurants() {
        return ResponseEntity.ok(ApiResponse.success("Restaurants fetched successfully", restaurantService.getAllRestaurants()));
    }

    @GetMapping("/restaurants/{restaurantId}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> getRestaurantById(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.success("Restaurant fetched successfully", restaurantService.getRestaurantById(restaurantId)));
    }

    @GetMapping("/owner/restaurants")
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getOwnerRestaurants(Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                "Owner restaurants fetched successfully",
                restaurantService.getOwnerRestaurants(principal.getName())
        ));
    }

    @PostMapping("/owner/restaurants")
    public ResponseEntity<ApiResponse<RestaurantResponse>> createOwnerRestaurant(
            Principal principal,
            @Valid @RequestBody OwnerRestaurantRequest request
    ) {
        RestaurantResponse response = restaurantService.createOwnerRestaurant(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Restaurant created successfully", response));
    }

    @PutMapping("/owner/restaurants/{restaurantId}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> updateOwnerRestaurant(
            @PathVariable Long restaurantId,
            Principal principal,
            @Valid @RequestBody OwnerRestaurantRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Restaurant updated successfully",
                restaurantService.updateOwnerRestaurant(restaurantId, principal.getName(), request)
        ));
    }

    @PostMapping("/admin/restaurants")
    public ResponseEntity<ApiResponse<RestaurantResponse>> createRestaurant(@Valid @RequestBody RestaurantRequest request) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Restaurant created successfully", response));
    }

    @PutMapping("/admin/restaurants/{restaurantId}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> updateRestaurant(
            @PathVariable Long restaurantId,
            @Valid @RequestBody RestaurantRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Restaurant updated successfully",
                restaurantService.updateRestaurant(restaurantId, request)
        ));
    }

    @DeleteMapping("/admin/restaurants/{restaurantId}")
    public ResponseEntity<ApiResponse<Object>> deleteRestaurant(@PathVariable Long restaurantId) {
        restaurantService.deleteRestaurant(restaurantId);
        return ResponseEntity.ok(ApiResponse.success("Restaurant deleted successfully", null));
    }
}

package com.foodorder.app.service;

import com.foodorder.app.dto.menu.MenuItemResponse;
import com.foodorder.app.dto.restaurant.OwnerRestaurantRequest;
import com.foodorder.app.dto.restaurant.RestaurantRequest;
import com.foodorder.app.dto.restaurant.RestaurantResponse;
import com.foodorder.app.entity.MenuItem;
import com.foodorder.app.entity.Restaurant;
import com.foodorder.app.entity.User;
import com.foodorder.app.enums.Role;
import com.foodorder.app.exception.BadRequestException;
import com.foodorder.app.exception.ResourceNotFoundException;
import com.foodorder.app.repository.MenuItemRepository;
import com.foodorder.app.repository.OrderRepository;
import com.foodorder.app.repository.RestaurantRepository;
import com.foodorder.app.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private static final Logger logger = LoggerFactory.getLogger(RestaurantService.class);

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderRepository orderRepository;

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::mapToResponseWithMenu)
                .toList();
    }

    public RestaurantResponse getRestaurantById(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        return mapToResponseWithMenu(restaurant);
    }

    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        User owner = getOwnerById(request.getOwnerId());
        if (!restaurantRepository.findByOwnerId(owner.getId()).isEmpty()) {
            throw new BadRequestException("This owner already manages a restaurant");
        }

        Restaurant restaurant = Restaurant.builder()
                .name(request.getName())
                .location(request.getLocation())
                .owner(owner)
                .build();

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        logger.info("Restaurant created by admin: {}", savedRestaurant.getName());
        return mapToResponseWithMenu(savedRestaurant);
    }

    public RestaurantResponse createOwnerRestaurant(String ownerEmail, OwnerRestaurantRequest request) {
        User owner = getUserByEmail(ownerEmail);
        if (owner.getRole() != Role.OWNER) {
            throw new BadRequestException("Only owners can create a restaurant");
        }
        if (!restaurantRepository.findByOwnerId(owner.getId()).isEmpty()) {
            throw new BadRequestException("Owner already has a restaurant");
        }

        Restaurant restaurant = Restaurant.builder()
                .name(request.getName())
                .location(request.getLocation())
                .owner(owner)
                .build();

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        logger.info("Restaurant created by owner {}: {}", ownerEmail, savedRestaurant.getName());
        return mapToResponseWithMenu(savedRestaurant);
    }

    public RestaurantResponse updateRestaurant(Long restaurantId, RestaurantRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        User owner = getOwnerById(request.getOwnerId());

        if (!owner.getId().equals(restaurant.getOwner().getId())
                && !restaurantRepository.findByOwnerId(owner.getId()).isEmpty()) {
            throw new BadRequestException("This owner already manages another restaurant");
        }

        restaurant.setName(request.getName());
        restaurant.setLocation(request.getLocation());
        restaurant.setOwner(owner);

        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);
        logger.info("Restaurant updated by admin: {}", updatedRestaurant.getId());
        return mapToResponseWithMenu(updatedRestaurant);
    }

    public RestaurantResponse updateOwnerRestaurant(Long restaurantId, String ownerEmail, OwnerRestaurantRequest request) {
        User owner = getUserByEmail(ownerEmail);
        Restaurant restaurant = restaurantRepository.findByIdAndOwnerId(restaurantId, owner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found for this owner"));

        restaurant.setName(request.getName());
        restaurant.setLocation(request.getLocation());
        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);
        logger.info("Restaurant {} updated by owner {}", restaurantId, ownerEmail);
        return mapToResponseWithMenu(updatedRestaurant);
    }

    public void deleteRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        if (orderRepository.existsByRestaurantId(restaurantId)) {
            throw new BadRequestException("Restaurant cannot be deleted because it has associated orders");
        }
        restaurantRepository.delete(restaurant);
        logger.info("Restaurant deleted: {}", restaurantId);
    }

    public List<RestaurantResponse> getOwnerRestaurants(String ownerEmail) {
        User owner = getUserByEmail(ownerEmail);
        return restaurantRepository.findByOwnerId(owner.getId())
                .stream()
                .map(this::mapToResponseWithMenu)
                .toList();
    }

    private User getOwnerById(Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));
        if (owner.getRole() != Role.OWNER) {
            throw new BadRequestException("Assigned user must have OWNER role");
        }
        return owner;
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private RestaurantResponse mapToResponseWithMenu(Restaurant restaurant) {
        List<MenuItemResponse> menuItems = menuItemRepository.findByRestaurantIdOrderByNameAsc(restaurant.getId())
                .stream()
                .map(this::mapMenuItem)
                .toList();

        return RestaurantResponse.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .location(restaurant.getLocation())
                .ownerId(restaurant.getOwner().getId())
                .ownerName(restaurant.getOwner().getName())
                .menuItems(menuItems)
                .build();
    }

    private MenuItemResponse mapMenuItem(MenuItem menuItem) {
        return MenuItemResponse.builder()
                .id(menuItem.getId())
                .name(menuItem.getName())
                .price(menuItem.getPrice())
                .restaurantId(menuItem.getRestaurant().getId())
                .build();
    }
}

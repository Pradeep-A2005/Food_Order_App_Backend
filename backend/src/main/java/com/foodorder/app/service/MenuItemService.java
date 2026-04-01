package com.foodorder.app.service;

import com.foodorder.app.dto.menu.MenuItemRequest;
import com.foodorder.app.dto.menu.MenuItemResponse;
import com.foodorder.app.entity.MenuItem;
import com.foodorder.app.entity.Restaurant;
import com.foodorder.app.entity.User;
import com.foodorder.app.enums.Role;
import com.foodorder.app.exception.BadRequestException;
import com.foodorder.app.exception.ResourceNotFoundException;
import com.foodorder.app.exception.UnauthorizedException;
import com.foodorder.app.repository.MenuItemRepository;
import com.foodorder.app.repository.OrderItemRepository;
import com.foodorder.app.repository.RestaurantRepository;
import com.foodorder.app.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MenuItemService {

    private static final Logger logger = LoggerFactory.getLogger(MenuItemService.class);

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;

    public List<MenuItemResponse> getMenuItemsByRestaurant(Long restaurantId) {
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        return menuItemRepository.findByRestaurantIdOrderByNameAsc(restaurantId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public MenuItemResponse createMenuItem(Long restaurantId, MenuItemRequest request, String currentUserEmail) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        User currentUser = getUser(currentUserEmail);
        validateRestaurantAccess(restaurant, currentUser);

        MenuItem menuItem = MenuItem.builder()
                .name(request.getName())
                .price(request.getPrice())
                .restaurant(restaurant)
                .build();

        MenuItem savedItem = menuItemRepository.save(menuItem);
        logger.info("Menu item created for restaurant {}: {}", restaurantId, savedItem.getName());
        return mapToResponse(savedItem);
    }

    public MenuItemResponse updateMenuItem(Long menuItemId, MenuItemRequest request, String currentUserEmail) {
        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
        User currentUser = getUser(currentUserEmail);
        validateRestaurantAccess(menuItem.getRestaurant(), currentUser);

        menuItem.setName(request.getName());
        menuItem.setPrice(request.getPrice());

        MenuItem updatedItem = menuItemRepository.save(menuItem);
        logger.info("Menu item updated: {}", menuItemId);
        return mapToResponse(updatedItem);
    }

    public void deleteMenuItem(Long menuItemId, String currentUserEmail) {
        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
        User currentUser = getUser(currentUserEmail);
        validateRestaurantAccess(menuItem.getRestaurant(), currentUser);
        if (orderItemRepository.existsByMenuItemId(menuItemId)) {
            throw new BadRequestException("Menu item cannot be deleted because it is part of existing orders");
        }

        menuItemRepository.delete(menuItem);
        logger.info("Menu item deleted: {}", menuItemId);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void validateRestaurantAccess(Restaurant restaurant, User currentUser) {
        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }
        if (currentUser.getRole() == Role.OWNER && restaurant.getOwner().getId().equals(currentUser.getId())) {
            return;
        }
        throw new UnauthorizedException("You are not allowed to manage this restaurant");
    }

    private MenuItemResponse mapToResponse(MenuItem menuItem) {
        return MenuItemResponse.builder()
                .id(menuItem.getId())
                .name(menuItem.getName())
                .price(menuItem.getPrice())
                .restaurantId(menuItem.getRestaurant().getId())
                .build();
    }
}

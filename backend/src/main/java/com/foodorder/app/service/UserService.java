package com.foodorder.app.service;

import com.foodorder.app.dto.user.UserResponse;
import com.foodorder.app.enums.Role;
import com.foodorder.app.exception.BadRequestException;
import com.foodorder.app.exception.ResourceNotFoundException;
import com.foodorder.app.repository.OrderRepository;
import com.foodorder.app.repository.RestaurantRepository;
import com.foodorder.app.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final OrderRepository orderRepository;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> UserResponse.builder()
                        .id(user.getId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .build())
                .toList();
    }

    public void deleteUser(Long userId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() == Role.ADMIN) {
            throw new BadRequestException("Admin users cannot be deleted");
        }
        if (restaurantRepository.existsByOwnerId(userId)) {
            throw new BadRequestException("User cannot be deleted because they own a restaurant");
        }
        if (orderRepository.existsByUserId(userId)) {
            throw new BadRequestException("User cannot be deleted because they have order history");
        }

        userRepository.delete(user);
    }
}

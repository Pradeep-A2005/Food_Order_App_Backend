package com.foodorder.app.service;

import com.foodorder.app.dto.auth.AuthResponse;
import com.foodorder.app.dto.auth.LoginRequest;
import com.foodorder.app.dto.auth.RegisterRequest;
import com.foodorder.app.entity.User;
import com.foodorder.app.enums.Role;
import com.foodorder.app.exception.BadRequestException;
import com.foodorder.app.repository.UserRepository;
import com.foodorder.app.security.JwtService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailService emailService;

    public AuthResponse register(RegisterRequest request, Role role) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (role == Role.ADMIN) {
            throw new BadRequestException("Admin registration is not allowed");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email is already registered");
        }

        User user = User.builder()
                .name(request.getName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build();

        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser);
        emailService.sendRegistrationEmail(savedUser.getEmail(), savedUser.getName());

        logger.info("New {} registered with email {}", role, savedUser.getEmail());
        return buildAuthResponse(savedUser, token);
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        String token = jwtService.generateToken(user);
        logger.info("User logged in with email {}", user.getEmail());
        return buildAuthResponse(user, token);
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}

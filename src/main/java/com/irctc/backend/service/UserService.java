package com.irctc.backend.service;

import com.irctc.backend.dto.AuthResponse;
import com.irctc.backend.dto.LoginRequest;
import com.irctc.backend.dto.UserRegistrationRequest;
import com.irctc.backend.entity.User;
import com.irctc.backend.repository.UserRepository;
import com.irctc.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public void registerUser(UserRegistrationRequest request) {
        log.info("Attempting to register new user with email: {}", request.email());

        // 1. Check if user already exists
        if (userRepository.findByEmail(request.email()).isPresent()) {
            log.warn("Registration failed. Email already exists: {}", request.email());
            throw new RuntimeException("Email is already registered!"); // We will create custom exceptions later
        }

        // 2. Map DTO to Entity and Encode Password
        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole("ROLE_USER");

        // 3. Save to database
        userRepository.save(user);
        log.info("User registered successfully with email: {}", request.email());
    }

    public AuthResponse authenticateUser(LoginRequest request) {
        log.info("Authentication attempt for email: {}", request.email());

        // 1. Fetch user by email
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // 2. Verify password hash matches
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            log.warn("Authentication failed: Wrong password for email {}", request.email());
            throw new RuntimeException("Invalid email or password");
        }

        // 3. Generate token and return response metadata
        String token = jwtService.generateToken(user.getEmail());
        log.info("User authenticated successfully: {}", request.email());

        return new AuthResponse(token, user.getEmail(), user.getRole());
    }
}
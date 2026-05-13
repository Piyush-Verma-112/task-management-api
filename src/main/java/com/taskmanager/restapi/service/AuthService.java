package com.taskmanager.restapi.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.taskmanager.restapi.dto.AuthResponse;
import com.taskmanager.restapi.dto.LoginRequest;
import com.taskmanager.restapi.dto.RegisterRequest;
import com.taskmanager.restapi.exception.ApiException;
import com.taskmanager.restapi.model.User;
import com.taskmanager.restapi.repository.UserRepository;
import com.taskmanager.restapi.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiException(
                    "Email already registered: " + request.getEmail(),
                    HttpStatus.CONFLICT);
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ApiException(
                    "Username already taken: " + request.getUsername(),
                    HttpStatus.CONFLICT);
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(User.Role.USER);

        userRepository.save(user);

        String token = jwtUtil.generateToken(
                user.getUsername(), user.getRole().name());
        return new AuthResponse(
                token, user.getUsername(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ApiException(
                        "User not found with email: " + request.getEmail(),
                        HttpStatus.NOT_FOUND));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {
            throw new ApiException(
                    "Invalid password", HttpStatus.UNAUTHORIZED);
        }

        String token = jwtUtil.generateToken(
                user.getUsername(), user.getRole().name());
        return new AuthResponse(
                token, user.getUsername(), user.getRole().name());
    }
}
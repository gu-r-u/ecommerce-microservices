package com.microservice.auth_service.controller;

import com.microservice.auth_service.dto.TokenResponse;
import com.microservice.auth_service.model.AuthUser;
import com.microservice.auth_service.repository.AuthUserRepository;
import com.microservice.auth_service.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthUserRepository repo;

    @Autowired
    private JwtUtil jwtUtil;

    // Register
    @PostMapping("/register")
    public AuthUser register(@RequestBody AuthUser user) {
        return repo.save(user);
    }

    // Login
    @PostMapping("/login")
    public TokenResponse login(@RequestBody AuthUser user) {

        AuthUser dbUser =
                repo.findByUsername(user.getUsername())
                        .orElseThrow(() -> new RuntimeException("User not found"));

        if (!dbUser.getPassword().equals(user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String accessToken = jwtUtil.generateAccessToken(dbUser.getUsername(), dbUser.getRole());
        String refreshToken = jwtUtil.generateRefreshToken(dbUser.getUsername());

        dbUser.setRefreshToken(refreshToken);
        repo.save(dbUser);

        return new TokenResponse(accessToken, refreshToken);
    }

    // Refresh Token API
    @PostMapping("/refresh")
    public TokenResponse refresh(@RequestBody Map<String, String> request) {

        String refreshToken = request.get("refreshToken");

        String username = jwtUtil.extractUsername(refreshToken);

        AuthUser user =
                repo.findByUsername(username)
                        .orElseThrow(() -> new RuntimeException("User not found"));

        if (!refreshToken.equals(user.getRefreshToken())) {
            throw new RuntimeException("Invalid refresh token");
        }

        String newAccessToken = jwtUtil.generateAccessToken(username, user.getRole());

        return new TokenResponse(newAccessToken, refreshToken);
    }
}

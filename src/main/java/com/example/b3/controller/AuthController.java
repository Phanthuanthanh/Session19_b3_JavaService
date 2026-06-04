package com.example.b3.controller;

import com.example.b3.entity.RefreshToken;
import com.example.b3.entity.User;
import com.example.b3.repository.UserRepository;
import com.example.b3.service.RefreshTokenService;
import com.example.b3.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RefreshTokenService refreshTokenService;
    private final TokenService tokenService;
    private final UserRepository userRepository;

    @PostMapping("/mock-login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request,
                                   @RequestHeader(value = "User-Agent", defaultValue = "Unknown Device") String userAgent) {
        String email = request.get("email");
        String deviceId = request.getOrDefault("deviceId", UUID.randomUUID().toString());

        User user = userRepository.findByEmail(email).orElseGet(() ->
                userRepository.save(User.builder().email(email).password("hashed_pass").build())
        );

        String accessToken = tokenService.generateAccessToken(user.getEmail());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId(), deviceId);

        return ResponseEntity.ok(Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken.getToken(),
                "deviceId", deviceId,
                "userAgent", userAgent
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String, String> request) {
        Long userId = Long.parseLong(request.get("userId"));
        String deviceId = request.get("deviceId");

        refreshTokenService.logoutDevice(userId, deviceId);
        return ResponseEntity.ok(Map.of("message", "Da dang xuat thanh cong khoi thiet bi: " + deviceId));
    }

    @PostMapping("/logoutAllDevices")
    public ResponseEntity<?> logoutAllDevices(@RequestBody Map<String, String> request) {
        Long userId = Long.parseLong(request.get("userId"));

        refreshTokenService.logoutAllDevices(userId);
        return ResponseEntity.ok(Map.of("message", "Da xoa toan bo phien lam viec tren tat ca thiet bi."));
    }
}
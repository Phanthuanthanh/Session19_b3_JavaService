package com.example.b3.service;

import com.example.b3.entity.RefreshToken;
import com.example.b3.entity.User;
import com.example.b3.repository.RefreshTokenRepository;
import com.example.b3.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    @Transactional
    public RefreshToken createRefreshToken(Long userId, String deviceId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Khong tim thay User"));

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(TimeUnit.DAYS.toMillis(7)))
                .deviceId(deviceId)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public void logoutDevice(Long userId, String deviceId) {
        refreshTokenRepository.deleteByUser_IdAndDeviceId(userId, deviceId);
    }

    @Transactional
    public void logoutAllDevices(Long userId) {
        refreshTokenRepository.deleteByUser_Id(userId);
    }

    @Transactional
    public void cleanupExpiredTokens() {
        refreshTokenRepository.deleteByExpiryDateBefore(Instant.now());
    }
}
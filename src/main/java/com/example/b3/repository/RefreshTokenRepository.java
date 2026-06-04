package com.example.b3.repository;

import com.example.b3.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import java.time.Instant;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Modifying
    void deleteByUser_IdAndDeviceId(Long userId, String deviceId);

    @Modifying
    void deleteByUser_Id(Long userId);

    @Modifying
    void deleteByExpiryDateBefore(Instant now);
}
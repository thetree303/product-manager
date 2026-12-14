package com.example.productmanager.auth.service;

import com.example.productmanager.auth.dto.RotateRefreshTokenResponse;
import com.example.productmanager.auth.entity.RefreshToken;
import com.example.productmanager.auth.repository.RefreshTokenRepository;
import com.example.productmanager.auth.util.RefreshTokenGenerator;
import com.example.productmanager.common.config.JwtProperties;
import com.example.productmanager.common.exception.InvalidTokenException;
import com.example.productmanager.user.entity.User;
import com.example.productmanager.user.enums.UserStatus;
import com.example.productmanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final UserRepository userRepository;
    private final JwtProperties jwtProperties;

    @Transactional
    public String create(Long userId) {
        User user = userRepository.getReferenceById(userId);
        return createFromUser(user, Instant.now());
    }

    @Transactional(noRollbackFor = InvalidTokenException.class)
    public RotateRefreshTokenResponse rotate(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidTokenException("Invalid token");
        }

        String hashedToken = refreshTokenGenerator.hashToken(rawToken);
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(hashedToken)
                .orElseThrow(() -> new InvalidTokenException("Invalid token"));

        User user = refreshToken.getUser();
        Instant now = Instant.now();

        if (refreshToken.isRevoked()) {
            refreshTokenRepository.revokeAllActiveByUserId(user.getId(), now);
            throw new InvalidTokenException("Invalid token");
        }

        if (refreshToken.isExpired()) {
            throw new InvalidTokenException("Invalid token");
        }

        if (!UserStatus.ACTIVE.equals(user.getStatus())) {
            refreshTokenRepository.revokeAllActiveByUserId(user.getId(), now);
            throw new InvalidTokenException("Invalid token");
        }

        int updated = refreshTokenRepository.revokeIfActive(refreshToken.getId(), now);
        if (updated == 0) {
            throw new InvalidTokenException("Invalid token");
        }

        String newRawToken = createFromUser(user, now);
        return new RotateRefreshTokenResponse(user, newRawToken);
    }

    @Transactional
    public void revokeToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        String hashedToken = refreshTokenGenerator.hashToken(rawToken);
        refreshTokenRepository.revokeToken(hashedToken, Instant.now());
    }

    @Transactional
    public void revokeAllByUserId(Long userId) {
        refreshTokenRepository.revokeAllActiveByUserId(userId, Instant.now());
    }

    // Helper tạo refresh token dùng chung
    private String createFromUser(User user, Instant now) {
        String rawToken = refreshTokenGenerator.generateRefreshToken();
        String hashedToken = refreshTokenGenerator.hashToken(rawToken);

        RefreshToken refreshToken = new RefreshToken(
                user,
                hashedToken,
                now.plus(jwtProperties.refreshTokenExpiration())
        );
        refreshTokenRepository.save(refreshToken);
        return rawToken;
    }

}

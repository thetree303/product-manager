package com.example.productmanager.auth.service;

import com.example.productmanager.auth.dto.AuthResult;
import com.example.productmanager.auth.dto.LoginRequest;
import com.example.productmanager.auth.dto.LoginResponse;
import com.example.productmanager.auth.dto.RotateRefreshTokenResponse;
import com.example.productmanager.security.principal.CustomUserDetails;
import com.example.productmanager.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthResult login(LoginRequest request) {
        String normalizedUsername = request.username().toLowerCase(Locale.ROOT);

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedUsername, request.password())
        );

        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        String accessToken = jwtService.generateAccessToken(
                userDetails.id(),
                userDetails.username(),
                userDetails.role()
        );

        String rawRefreshToken = refreshTokenService.create(userDetails.id());

        return new AuthResult(
                new LoginResponse(
                        accessToken,
                        "Bearer",
                        jwtService.getAccessTokenExpirationSeconds()
                ),
                rawRefreshToken
        );
    }

    public AuthResult refresh(String rawRefreshToken) {
        RotateRefreshTokenResponse response = refreshTokenService.rotate(rawRefreshToken);

        User user = response.user();
        String newAccessToken = jwtService.generateAccessToken(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );

        return new AuthResult(
                new LoginResponse(
                        newAccessToken,
                        "Bearer",
                        jwtService.getAccessTokenExpirationSeconds()
                ),
                response.rawToken()
        );
    }

    public void logout(String rawRefreshToken) {
        refreshTokenService.revokeToken(rawRefreshToken);
    }
}

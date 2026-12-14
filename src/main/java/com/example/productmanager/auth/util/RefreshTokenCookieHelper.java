package com.example.productmanager.auth.util;

import com.example.productmanager.common.config.JwtProperties;
import com.example.productmanager.common.config.RefreshCookieProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefreshTokenCookieHelper {
    private final RefreshCookieProperties refreshCookieProperties;
    private final JwtProperties jwtProperties;

    public ResponseCookie create(String rawRefreshToken) {
        return ResponseCookie
                .from(refreshCookieProperties.name(), rawRefreshToken)
                .httpOnly(true)
                .sameSite(refreshCookieProperties.sameSite())
                .secure(refreshCookieProperties.secure())
                .path(refreshCookieProperties.path())
                .maxAge(jwtProperties.refreshTokenExpiration())
                .build();
    }

    public ResponseCookie clear() {
        return ResponseCookie
                .from(refreshCookieProperties.name(), "")
                .httpOnly(true)
                .secure(refreshCookieProperties.secure())
                .sameSite(refreshCookieProperties.sameSite())
                .path(refreshCookieProperties.path())
                .maxAge(0)
                .build();
    }

    public Optional<String> extract(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        return Arrays.stream(cookies)
                .filter(c -> refreshCookieProperties.name().equals(c.getName()))
                .map(Cookie::getValue)
                .filter(v -> v != null && !v.isBlank())
                .findFirst();
    }
}

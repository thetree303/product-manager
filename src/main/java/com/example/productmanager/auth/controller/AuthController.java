package com.example.productmanager.auth.controller;

import com.example.productmanager.auth.dto.AuthResult;
import com.example.productmanager.auth.dto.LoginRequest;
import com.example.productmanager.auth.dto.LoginResponse;
import com.example.productmanager.auth.service.AuthService;
import com.example.productmanager.auth.util.RefreshTokenCookieHelper;
import com.example.productmanager.common.exception.InvalidTokenException;
import com.example.productmanager.security.principal.CustomUserDetails;
import com.example.productmanager.user.dto.UserRegisterRequest;
import com.example.productmanager.user.dto.UserResponse;
import com.example.productmanager.user.enums.UserRole;
import com.example.productmanager.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final UserService userService;
    private final RefreshTokenCookieHelper cookieHelper;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody UserRegisterRequest req
    ) {
        UserResponse res = userService.create(req, UserRole.CUSTOMER);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest req,
            HttpServletResponse response
    ) {
        AuthResult authResult = authService.login(req);

        ResponseCookie cookie = cookieHelper.create(authResult.rawRefreshToken());
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.status(HttpStatus.OK).body(authResult.response());
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        try {
            String oldRawToken = cookieHelper.extract(request)
                    .orElseThrow(() -> new InvalidTokenException("Invalid token"));

            AuthResult authResult = authService.refresh(oldRawToken);

            ResponseCookie cookie = cookieHelper.create(authResult.rawRefreshToken());
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

            return ResponseEntity.status(HttpStatus.OK).body(authResult.response());

        } catch (InvalidTokenException e) {
            ResponseCookie cookie = cookieHelper.clear();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

            throw e;
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        cookieHelper.extract(request).ifPresent(authService::logout);
        ResponseCookie cookie = cookieHelper.clear();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(userService.findOne(principal.id()));
    }
}

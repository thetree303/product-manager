package com.example.productmanager.auth.controller;

import com.example.productmanager.auth.dto.LoginRequest;
import com.example.productmanager.auth.dto.LoginResponse;
import com.example.productmanager.auth.service.AuthService;
import com.example.productmanager.security.principal.CustomUserDetails;
import com.example.productmanager.user.dto.UserRegisterRequest;
import com.example.productmanager.user.dto.UserResponse;
import com.example.productmanager.user.enums.UserRole;
import com.example.productmanager.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody UserRegisterRequest req
    ) {
        UserResponse res = userService.create(req, UserRole.CUSTOMER);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest req
    ) {
        LoginResponse res = authService.login(req);
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(userService.findOne(principal.id()));
    }
}

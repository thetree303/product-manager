package com.example.productmanager.user.controller;

import com.example.productmanager.user.dto.UserRegisterRequest;
import com.example.productmanager.user.dto.UserResponse;
import com.example.productmanager.user.enums.UserRole;
import com.example.productmanager.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/auth/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody UserRegisterRequest req
    ) {
        UserResponse res = userService.create(req, UserRole.CUSTOMER);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @GetMapping("/auth/me")
    public ResponseEntity<UserResponse> getMe() {
        Long currentId = 1L;     // se thay bang id nguoi dung sau khi bo sung xac thuc
        return ResponseEntity.ok(userService.findOne(currentId));
    }

}

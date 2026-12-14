package com.example.productmanager.user.controller;

import com.example.productmanager.security.principal.CustomUserDetails;
import com.example.productmanager.user.dto.UserChangePasswordRequest;
import com.example.productmanager.user.dto.UserResponse;
import com.example.productmanager.user.dto.UserStaffRegisterRequest;
import com.example.productmanager.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<UserResponse> createByStaff(
            @Valid @RequestBody UserStaffRegisterRequest req
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createByStaff(req));
    }

    @GetMapping()
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<Page<UserResponse>> findAllByStaff(
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(userService.findAllByStaff(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<UserResponse> findOne(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(userService.findOne(id));
    }

    @PostMapping("/change-password")
    @PreAuthorize("hasAnyRole('STAFF', 'CUSTOMER')")
    public ResponseEntity<UserResponse> changePassword(
            @Valid @RequestBody UserChangePasswordRequest req,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(userService.changePassword(
                        principal.id(),
                        req
                ));
    }
}

package com.example.productmanager.user.controller;

import com.example.productmanager.security.principal.CustomUserDetails;
import com.example.productmanager.user.dto.CustomerResponse;
import com.example.productmanager.user.dto.UpdateCustomerRequest;
import com.example.productmanager.user.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;

    @PreAuthorize("hasRole('STAFF')")
    @GetMapping
    public ResponseEntity<Page<CustomerResponse>> staffFindAll(
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(customerService.findAll(pageable));
    }

    @PreAuthorize("hasRole('STAFF')")
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> staffFindById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/me")
    public ResponseEntity<CustomerResponse> customerFindMe(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(customerService.findByUserId(principal.id()));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PatchMapping("/me")
    public ResponseEntity<CustomerResponse> customerUpdateMe(
            @Valid @RequestBody UpdateCustomerRequest req,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(customerService.updateByUserId(principal.id(), req));
    }
}

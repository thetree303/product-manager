package com.example.productmanager.product.controller;

import com.example.productmanager.product.dto.CreateProductRequest;
import com.example.productmanager.product.dto.ProductResponse;
import com.example.productmanager.product.dto.UpdateProductRequest;
import com.example.productmanager.product.dto.UpdateProductResponse;
import com.example.productmanager.product.service.ProductService;
import com.example.productmanager.security.principal.CustomUserDetails;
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
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'CUSTOMER')")
    public ResponseEntity<Page<ProductResponse>> findAll(
            @PageableDefault(size = 10, sort = "id") Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(productService.findAll(pageable, principal.role()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STAFF', 'CUSTOMER')")
    public ResponseEntity<ProductResponse> findById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(productService.findById(id, principal.role()));
    }

    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<ProductResponse> create(
            @Valid @RequestBody CreateProductRequest req
    ) {
        ProductResponse res = productService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<UpdateProductResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest req
    ) {
        UpdateProductResponse res = productService.update(id, req);
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }
}

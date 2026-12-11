package com.example.productmanager.inventory.controller;

import com.example.productmanager.inventory.dto.*;
import com.example.productmanager.inventory.service.InventoryAdjustmentService;
import com.example.productmanager.inventory.service.InventoryItemService;
import com.example.productmanager.inventory.service.InventoryLevelService;
import com.example.productmanager.security.principal.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@PreAuthorize("hasRole('STAFF')")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryItemService inventoryItemService;
    private final InventoryLevelService inventoryLevelService;
    private final InventoryAdjustmentService inventoryAdjustmentService;

    @PostMapping("/connect")
    public ResponseEntity<InventoryLevelResponse> connectInventoryItem(
            @RequestBody @Valid InventoryConnectRequest req
    ) {
        InventoryLevelResponse res = inventoryLevelService.connect(req.inventoryItemId(), req.locationId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(res);
    }

    @GetMapping()
    public ResponseEntity<Page<InventoryLevelResponse>> getInventoryLevel(
            @RequestParam(required = false) Long inventoryItemId,
            @RequestParam(required = false) Long locationId,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(inventoryLevelService.getInventoryLevel(
                pageable,
                inventoryItemId,
                locationId
        ));
    }

    @GetMapping("/adjustments")
    public ResponseEntity<Page<InventoryAdjustmentResponse>> getAdjustments(
            @RequestParam Long inventoryItemId,
            @RequestParam Long locationId,
            @PageableDefault(size = 10, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(inventoryAdjustmentService.findAll(
                inventoryItemId,
                locationId,
                pageable
        ));
    }

    @PostMapping("/adjust")
    public ResponseEntity<InventoryAdjustmentResponse> adjustInventoryItem(
            @Valid @RequestBody InventoryAdjustmentRequest req,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        InventoryAdjustmentResponse res = inventoryAdjustmentService.create(req, principal.id());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(res);
    }

    @PatchMapping("/items/{id}")
    public ResponseEntity<InventoryItemResponse> updateInventoryItem(
            @PathVariable Long id,
            @Valid @RequestBody UpdateInventoryItemRequest req
    ) {
        InventoryItemResponse res = inventoryItemService.update(id, req);
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }
}

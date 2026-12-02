package com.example.productmanager.inventory;

import com.example.productmanager.inventory.dto.*;
import com.example.productmanager.inventory.mapper.InventoryAdjustmentMapper;
import com.example.productmanager.inventory.mapper.InventoryLevelMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryItemService inventoryItemService;
    private final InventoryLevelService inventoryLevelService;
    private final InventoryAdjustmentService inventoryAdjustmentService;

    private final InventoryLevelMapper inventoryLevelMapper;
    private final InventoryAdjustmentMapper inventoryAdjustmentMapper;

    @PostMapping("/connect")
    public ResponseEntity<InventoryLevelResponse> connectInventoryItem(
            @RequestBody @Valid InventoryConnectRequest req
    ) {
        InventoryLevel res = inventoryLevelService.connect(req.inventoryItemId(), req.locationId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(inventoryLevelMapper.toResponse(res));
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
            @Valid @RequestBody InventoryAdjustmentRequest req
    ) {
        InventoryAdjustment res = inventoryAdjustmentService.create(req);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(inventoryAdjustmentMapper.toResponse(res));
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

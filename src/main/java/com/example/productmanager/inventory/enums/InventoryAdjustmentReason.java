package com.example.productmanager.inventory.enums;

import com.example.productmanager.common.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InventoryAdjustmentReason {
    INVENTORY_INITIALIZE("inventory_initialize"),
    INVENTORY_ADJUST("inventory_adjust"),
    INVENTORY_CHANGE_BY_DAMAGED("inventory_change_by_damaged"),
    INVENTORY_CHANGE_BY_CORRECTION("inventory_change_by_correction");

    @JsonValue
    private final String value;

    @JsonCreator
    public static InventoryAdjustmentReason fromValue(String value) {
        for (InventoryAdjustmentReason reason : InventoryAdjustmentReason.values()) {
            if (reason.value.equals(value)) {
                return reason;
            }
        }
        throw new BusinessException("Invalid value: " + value);
    }
}

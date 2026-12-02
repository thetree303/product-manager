package com.example.productmanager.product.enums;

import com.example.productmanager.common.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProductStatus {
    DRAFT("draft"),
    ACTIVE("active"),
    ARCHIVED("archived");

    @JsonValue
    private final String value;

    @JsonCreator
    public static ProductStatus fromValue(String value) {
        for (ProductStatus status : ProductStatus.values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new BusinessException("Invalid value: " + value);
    }
}

package com.example.productmanager.location.enums;

import com.example.productmanager.common.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LocationStatus {
    ACTIVE("active"),
    INACTIVE("inactive");

    @JsonValue
    private final String value;

    @JsonCreator
    public static LocationStatus fromValue(String value) {
        for (LocationStatus status : LocationStatus.values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new BusinessException("Invalid value: " + value);
    }
}

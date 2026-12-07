package com.example.productmanager.user.enums;

import com.example.productmanager.common.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserRole {
    STAFF("staff"),
    CUSTOMER("customer");

    @JsonValue
    private final String value;

    @JsonCreator
    public static UserRole fromValue(String value) {
        for (UserRole role : UserRole.values()) {
            if (role.value.equals(value)) {
                return role;
            }
        }
        throw new BusinessException("Invalid value: " + value);
    }
}

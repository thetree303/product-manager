package com.example.productmanager.user.mapper;

import com.example.productmanager.user.dto.UserRegisterRequest;
import com.example.productmanager.user.dto.UserResponse;
import com.example.productmanager.user.dto.UserStaffRegisterRequest;
import com.example.productmanager.user.entity.User;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public UserRegisterRequest fromStaffRequestToNormalRequest(UserStaffRegisterRequest req) {
        return new UserRegisterRequest(
                req.username(),
                req.password()
        );
    }
}

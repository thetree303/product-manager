package com.example.productmanager.security.mapper;

import com.example.productmanager.security.principal.CustomUserDetails;
import com.example.productmanager.user.entity.User;
import com.example.productmanager.user.enums.UserStatus;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class CustomUserDetailsMapper {
    public CustomUserDetails fromUser(User user) {
        return new CustomUserDetails(
                user.getId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getRole(),
                UserStatus.ACTIVE.equals(user.getStatus())
        );
    }

}

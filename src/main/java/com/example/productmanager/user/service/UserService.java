package com.example.productmanager.user.service;

import com.example.productmanager.auth.service.RefreshTokenService;
import com.example.productmanager.common.config.BootstrapStaffProperties;
import com.example.productmanager.common.exception.BusinessException;
import com.example.productmanager.common.exception.DuplicateResourceException;
import com.example.productmanager.common.exception.ResourceNotFoundException;
import com.example.productmanager.common.utils.PageableValidator;
import com.example.productmanager.user.dto.UserChangePasswordRequest;
import com.example.productmanager.user.dto.UserRegisterRequest;
import com.example.productmanager.user.dto.UserResponse;
import com.example.productmanager.user.dto.UserStaffRegisterRequest;
import com.example.productmanager.user.entity.User;
import com.example.productmanager.user.enums.UserRole;
import com.example.productmanager.user.enums.UserStatus;
import com.example.productmanager.user.mapper.UserMapper;
import com.example.productmanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final CustomerService customerService;
    private final RefreshTokenService refreshTokenService;

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "username", "role", "status", "createdAt", "updatedAt"
    );

    @Transactional
    public UserResponse create(UserRegisterRequest req, UserRole role) {
        String normalizedUsername = req.username().toLowerCase(Locale.ROOT);


        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new DuplicateResourceException("Username already exists!");
        }

        if (req.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException("Password exceeds limit");
        }

        User user = new User(
                normalizedUsername,
                passwordEncoder.encode(req.password()),
                role
        );
        User savedUser = userRepository.save(user);

        if (UserRole.CUSTOMER.equals(role)) {
            customerService.createCustomer(savedUser);
        }

        return userMapper.toResponse(savedUser);
    }

    @Transactional
    public UserResponse createByStaff(UserStaffRegisterRequest req) {
        return create(
                userMapper.fromStaffRequestToNormalRequest(req),
                req.role()
        );
    }

    @Transactional
    public void createBootstrap(
            BootstrapStaffProperties properties
    ) {
        if (!properties.enabled()) {
            return;
        }

        if (properties.username() == null || properties.username().isBlank() ||
                properties.password() == null || properties.password().isBlank()) {
            return;
        }

        String normalizedUsername = properties.username().toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsername(normalizedUsername)) {
            log.info("Default staff user with username \"{}\" already created.",
                    normalizedUsername
            );
            return;
        }

        if (properties.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException("Password exceeds limit");
        }

        User user = new User(
                normalizedUsername,
                passwordEncoder.encode(properties.password()),
                UserRole.STAFF
        );
        User savedUser = userRepository.save(user);
        log.info("Default staff user created with username: \"{}\"", savedUser.getUsername());
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> findAllByStaff(Pageable pageable) {
        return userRepository
                .findAll(PageableValidator.validate(pageable, ALLOWED_SORT_FIELDS, 30))
                .map(userMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse findOne(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse changePassword(Long id, UserChangePasswordRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (UserStatus.INACTIVE.equals(user.getStatus())) {
            throw new BusinessException("User is inactive.");
        }

        if (!passwordEncoder.matches(req.oldPassword(), user.getPasswordHash())) {
            throw new BusinessException("Current password is incorrect!");
        }

        if (req.newPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException("Password exceeds limit");
        }

        user.changePassword(
                passwordEncoder.encode(req.newPassword())
        );
        userRepository.flush();
        refreshTokenService.revokeAllByUserId(user.getId());

        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse deactivateAccount(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (UserStatus.INACTIVE.equals(user.getStatus())) {
            throw new BusinessException("User is currently inactive.");
        }

        user.changeStatus(UserStatus.INACTIVE);
        userRepository.flush();
        refreshTokenService.revokeAllByUserId(user.getId());

        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse activateAccount(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (UserStatus.ACTIVE.equals(user.getStatus())) {
            throw new BusinessException("User is currently active.");
        }

        user.changeStatus(UserStatus.ACTIVE);
        userRepository.flush();
        return userMapper.toResponse(user);
    }
}

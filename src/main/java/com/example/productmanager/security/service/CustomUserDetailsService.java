package com.example.productmanager.security.service;

import com.example.productmanager.security.mapper.CustomUserDetailsMapper;
import com.example.productmanager.security.principal.CustomUserDetails;
import com.example.productmanager.user.entity.User;
import com.example.productmanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    private final CustomUserDetailsMapper customUserDetailsMapper;

    @Override
    public CustomUserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {
        if (username == null || username.isBlank()) {
            throw new UsernameNotFoundException("Invalid username");
        }

        String normalizedUsername = username.toLowerCase(Locale.ROOT);

        User user = userRepository.findByUsername(normalizedUsername)
                .orElseThrow(() -> new UsernameNotFoundException(normalizedUsername));

        return customUserDetailsMapper.fromUser(user);
    }

    public CustomUserDetails loadUserById(Long id)
            throws UsernameNotFoundException {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException(id.toString()));

        return customUserDetailsMapper.fromUser(user);
    }
}

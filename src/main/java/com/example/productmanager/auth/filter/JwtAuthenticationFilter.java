package com.example.productmanager.auth.filter;

import com.example.productmanager.auth.dto.AccessTokenClaims;
import com.example.productmanager.auth.service.JwtService;
import com.example.productmanager.common.exception.InvalidTokenException;
import com.example.productmanager.security.principal.CustomUserDetails;
import com.example.productmanager.security.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                AccessTokenClaims claims = jwtService.validateAccessToken(token);

                CustomUserDetails userDetails = customUserDetailsService
                        .loadUserById(claims.userId());

                SecurityContext context = getSecurityContext(userDetails);
                SecurityContextHolder.setContext(context);
            }
        } catch (InvalidTokenException | AuthenticationException e) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    private static @NonNull SecurityContext getSecurityContext(
            CustomUserDetails userDetails
    ) {
        if (!userDetails.isEnabled()) {
            throw new DisabledException("Account is inactive.");
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        return context;
    }
}

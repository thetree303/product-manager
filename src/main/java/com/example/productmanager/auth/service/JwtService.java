package com.example.productmanager.auth.service;

import com.example.productmanager.auth.dto.AccessTokenClaims;
import com.example.productmanager.common.config.JwtProperties;
import com.example.productmanager.common.exception.InvalidTokenException;
import com.example.productmanager.user.enums.UserRole;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    private final JwtProperties jwtProperties;
    private final JWSSigner jwsSigner;
    private final JWSVerifier jwsVerifier;

    public JwtService(JwtProperties jwtProperties) throws JOSEException {
        SecretKey secretKey = jwtProperties.secretKey();

        this.jwtProperties = jwtProperties;
        this.jwsSigner = new MACSigner(secretKey);
        this.jwsVerifier = new MACVerifier(secretKey);
    }

    public String generateAccessToken(
            Long userId,
            String username,
            UserRole role
    ) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(jwtProperties.accessTokenExpiration());

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(String.valueOf(userId))
                .jwtID(UUID.randomUUID().toString())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(expiresAt))
                .claim("username", username)
                .claim("role", role.name())
                .claim("token_type", "access")
                .build();

        JWSHeader jwsHeader = new JWSHeader.Builder(JWSAlgorithm.HS256)
                .type(JOSEObjectType.JWT)
                .build();

        try {
            SignedJWT signedJWT = new SignedJWT(jwsHeader, jwtClaimsSet);
            signedJWT.sign(jwsSigner);

            return signedJWT.serialize();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public AccessTokenClaims validateAccessToken(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new InvalidTokenException("Invalid access token");
        }

        try {
            SignedJWT signedJWT = SignedJWT.parse(accessToken);

            if (!JWSAlgorithm.HS256.equals(signedJWT.getHeader().getAlgorithm())) {
                throw new InvalidTokenException("Invalid algorithm");
            }

            if (!signedJWT.verify(jwsVerifier)) {
                throw new InvalidTokenException("Invalid signature");
            }

            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

            Instant now = Instant.now();
            Instant expiresAt = claims.getExpirationTime().toInstant();

            if (expiresAt == null || !expiresAt.isAfter(now)) {
                throw new InvalidTokenException("Token expired");
            }

            if (!"access".equals(claims.getStringClaim("token_type"))) {
                throw new InvalidTokenException("Invalid token type");
            }

            String subject = claims.getSubject();
            String username = claims.getStringClaim("username");
            String role = claims.getStringClaim("role");
            String jti = claims.getJWTID();

            if (subject == null || username == null || role == null || jti == null) {
                throw new InvalidTokenException("Missing required claims");
            }

            return new AccessTokenClaims(
                    Long.parseLong(subject),
                    username,
                    UserRole.valueOf(role),
                    jti,
                    expiresAt
            );

        } catch (InvalidTokenException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidTokenException("Invalid access token");
        }
    }

    public long getAccessTokenExpirationSeconds() {
        return jwtProperties.accessTokenExpiration().toSeconds();
    }
}

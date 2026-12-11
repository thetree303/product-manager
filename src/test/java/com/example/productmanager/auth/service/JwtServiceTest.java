
package com.example.productmanager.auth.service;

import com.example.productmanager.auth.dto.AccessTokenClaims;
import com.example.productmanager.common.config.JwtProperties;
import com.example.productmanager.common.exception.InvalidTokenException;
import com.example.productmanager.user.enums.UserRole;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private JwtService jwtService;

    private final Long userId = 123L;
    private final String username = "testuser";
    private final UserRole role = UserRole.values()[0];

    // Test secret: 32 bytes
    private final byte[] secretBytes = new byte[32];

    @BeforeEach
    void setUp() throws JOSEException {
        String secret = Base64.getEncoder()
                .encodeToString(secretBytes);

        JwtProperties jwtProperties = new JwtProperties(
                secret,
                Duration.ofMinutes(15),
                Duration.ofDays(7)
        );

        jwtService = new JwtService(jwtProperties);
    }

    // ==========================================
    // GENERATE ACCESS TOKEN
    // ==========================================

    @Test
    void generateAccessToken_shouldReturnValidJwt() {
        String token = jwtService.generateAccessToken(
                userId,
                username,
                role
        );

        assertThat(token).isNotBlank();

        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    void generateAccessToken_shouldContainCorrectClaims() throws Exception {
        String token = jwtService.generateAccessToken(
                userId,
                username,
                role
        );

        SignedJWT signedJWT = SignedJWT.parse(token);
        JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

        assertThat(claims.getSubject())
                .isEqualTo(String.valueOf(userId));

        assertThat(claims.getStringClaim("username"))
                .isEqualTo(username);

        assertThat(claims.getStringClaim("role"))
                .isEqualTo(role.name());

        assertThat(claims.getStringClaim("token_type"))
                .isEqualTo("access");

        assertThat(claims.getJWTID()).isNotBlank();

        assertThat(claims.getIssueTime()).isNotNull();
        assertThat(claims.getExpirationTime()).isNotNull();

        assertThat(signedJWT.getHeader().getAlgorithm())
                .isEqualTo(JWSAlgorithm.HS256);
    }

    // ==========================================
    // VALIDATE ACCESS TOKEN - SUCCESS
    // ==========================================

    @Test
    void validateAccessToken_shouldReturnClaims_whenTokenIsValid() {
        String token = jwtService.generateAccessToken(
                userId,
                username,
                role
        );

        AccessTokenClaims claims =
                jwtService.validateAccessToken(token);

        assertThat(claims.userId()).isEqualTo(userId);
        assertThat(claims.username()).isEqualTo(username);
        assertThat(claims.role()).isEqualTo(role);
        assertThat(claims.tokenId()).isNotBlank();
        assertThat(claims.expiresAt()).isAfter(Instant.now());
    }

    // ==========================================
    // VALIDATE ACCESS TOKEN - INVALID INPUT
    // ==========================================

    @Test
    void validateAccessToken_shouldThrow_whenTokenIsNull() {
        assertInvalidToken(null);
    }

    @Test
    void validateAccessToken_shouldThrow_whenTokenIsBlank() {
        assertInvalidToken("   ");
    }

    @Test
    void validateAccessToken_shouldThrow_whenTokenIsMalformed() {
        assertInvalidToken("invalid.jwt.token");
    }

    // ==========================================
    // VALIDATE ACCESS TOKEN - SIGNATURE
    // ==========================================

    @Test
    void validateAccessToken_shouldThrow_whenSignatureIsInvalid()
            throws Exception {

        byte[] anotherSecret = new byte[32];
        anotherSecret[0] = 1;

        String token = createSignedToken(
                validClaims(),
                JWSAlgorithm.HS256,
                anotherSecret
        );

        assertInvalidToken(token);
    }

    @Test
    void validateAccessToken_shouldThrow_whenAlgorithmIsInvalid()
            throws Exception {

        byte[] anotherSecret = new byte[64];

        String token = createSignedToken(
                validClaims(),
                JWSAlgorithm.HS512,
                anotherSecret
        );

        assertInvalidToken(token);
    }

    // ==========================================
    // VALIDATE ACCESS TOKEN - EXPIRATION
    // ==========================================

    @Test
    void validateAccessToken_shouldThrow_whenTokenIsExpired()
            throws Exception {

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(String.valueOf(userId))
                .jwtID(UUID.randomUUID().toString())
                .issueTime(Date.from(Instant.now().minusSeconds(120)))
                .expirationTime(Date.from(Instant.now().minusSeconds(60)))
                .claim("username", username)
                .claim("role", role.name())
                .claim("token_type", "access")
                .build();

        String token = createSignedToken(
                claims,
                JWSAlgorithm.HS256,
                secretBytes
        );

        assertInvalidToken(token);
    }

    @Test
    void validateAccessToken_shouldThrow_whenExpirationIsMissing()
            throws Exception {

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(String.valueOf(userId))
                .jwtID(UUID.randomUUID().toString())
                .claim("username", username)
                .claim("role", role.name())
                .claim("token_type", "access")
                .build();

        String token = createSignedToken(
                claims,
                JWSAlgorithm.HS256,
                secretBytes
        );

        assertInvalidToken(token);
    }

    // ==========================================
    // VALIDATE ACCESS TOKEN - TOKEN TYPE
    // ==========================================

    @Test
    void validateAccessToken_shouldThrow_whenTokenTypeIsRefresh()
            throws Exception {

        JWTClaimsSet claims = new JWTClaimsSet.Builder(validClaims())
                .claim("token_type", "refresh")
                .build();

        String token = createSignedToken(
                claims,
                JWSAlgorithm.HS256,
                secretBytes
        );

        assertInvalidToken(token);
    }

    @Test
    void validateAccessToken_shouldThrow_whenTokenTypeIsMissing()
            throws Exception {

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(String.valueOf(userId))
                .jwtID(UUID.randomUUID().toString())
                .expirationTime(Date.from(Instant.now().plusSeconds(600)))
                .claim("username", username)
                .claim("role", role.name())
                .build();

        String token = createSignedToken(
                claims,
                JWSAlgorithm.HS256,
                secretBytes
        );

        assertInvalidToken(token);
    }

    // ==========================================
    // VALIDATE ACCESS TOKEN - CLAIMS
    // ==========================================

    @Test
    void validateAccessToken_shouldThrow_whenSubjectIsNotNumeric()
            throws Exception {

        JWTClaimsSet claims = new JWTClaimsSet.Builder(validClaims())
                .subject("not-a-number")
                .build();

        assertInvalidToken(createSignedToken(
                claims, JWSAlgorithm.HS256, secretBytes
        ));
    }

    @Test
    void validateAccessToken_shouldThrow_whenRoleIsInvalid()
            throws Exception {

        JWTClaimsSet claims = new JWTClaimsSet.Builder(validClaims())
                .claim("role", "INVALID_ROLE")
                .build();

        assertInvalidToken(createSignedToken(
                claims, JWSAlgorithm.HS256, secretBytes
        ));
    }

    @Test
    void validateAccessToken_shouldThrow_whenUsernameIsMissing()
            throws Exception {

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(String.valueOf(userId))
                .jwtID(UUID.randomUUID().toString())
                .expirationTime(Date.from(Instant.now().plusSeconds(600)))
                .claim("role", role.name())
                .claim("token_type", "access")
                .build();

        assertInvalidToken(createSignedToken(
                claims, JWSAlgorithm.HS256, secretBytes
        ));
    }

    @Test
    void validateAccessToken_shouldThrow_whenJtiIsMissing()
            throws Exception {

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(String.valueOf(userId))
                .expirationTime(Date.from(Instant.now().plusSeconds(600)))
                .claim("username", username)
                .claim("role", role.name())
                .claim("token_type", "access")
                .build();

        assertInvalidToken(createSignedToken(
                claims, JWSAlgorithm.HS256, secretBytes
        ));
    }

    // ==========================================
    // TEST HELPERS
    // ==========================================

    private void assertInvalidToken(String token) {
        assertThatThrownBy(
                () -> jwtService.validateAccessToken(token)
        ).isInstanceOf(InvalidTokenException.class);
    }

    private JWTClaimsSet validClaims() {
        Instant now = Instant.now();

        return new JWTClaimsSet.Builder()
                .subject(String.valueOf(userId))
                .jwtID(UUID.randomUUID().toString())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(600)))
                .claim("username", username)
                .claim("role", role.name())
                .claim("token_type", "access")
                .build();
    }

    private String createSignedToken(
            JWTClaimsSet claims,
            JWSAlgorithm algorithm,
            byte[] signingKey
    ) throws Exception {

        JWSHeader header = new JWSHeader.Builder(algorithm)
                .type(JOSEObjectType.JWT)
                .build();

        SignedJWT signedJWT = new SignedJWT(header, claims);
        signedJWT.sign(new MACSigner(signingKey));

        return signedJWT.serialize();
    }
}

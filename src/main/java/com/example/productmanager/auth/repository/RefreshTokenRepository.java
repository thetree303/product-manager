package com.example.productmanager.auth.repository;

import com.example.productmanager.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    @EntityGraph(attributePaths = "user")
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Modifying(flushAutomatically = true)
    @Query("UPDATE RefreshToken rt " +
            "SET rt.revokedAt = :now " +
            "WHERE rt.id = :id AND rt.revokedAt IS NULL"
    )
    int revokeIfActive(
            @Param("id") Long id,
            @Param("now") Instant now
    );

    @Modifying(flushAutomatically = true)
    @Query("UPDATE RefreshToken rt " +
            "SET rt.revokedAt = :now " +
            "WHERE rt.user.id = :userId AND rt.revokedAt IS NULL"
    )
    void revokeAllActiveByUserId(
            @Param("userId") Long userId,
            @Param("now") Instant now
    );

    @Modifying(flushAutomatically = true)
    @Query("UPDATE RefreshToken rt " +
            "SET rt.revokedAt = :now " +
            "WHERE rt.tokenHash = :hashedToken AND rt.revokedAt IS NULL"
    )
    void revokeToken(
            @Param("hashedToken") String hashedToken,
            @Param("now") Instant now
    );
}

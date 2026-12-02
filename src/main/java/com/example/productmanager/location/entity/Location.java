package com.example.productmanager.location.entity;

import com.example.productmanager.common.exception.BusinessException;
import com.example.productmanager.location.enums.LocationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "locations")
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", nullable = true, length = 2000)
    private String description;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private LocationStatus status = LocationStatus.ACTIVE;

    @Setter
    @Column(name = "default_location", nullable = false)
    private Boolean defaultLocation = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;


    public Location(
            String code,
            String name,
            String description,
            Boolean defaultLocation
    ) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.defaultLocation = defaultLocation;
    }

    public void update(
            String code,
            String name,
            String description,
            LocationStatus status
    ) {
        boolean modified = false;

        if (code != null && !code.isBlank()) {
            this.code = code;
            modified = true;
        }

        if (name != null && !name.isBlank()) {
            this.name = name;
            modified = true;
        }

        if (description != null) {
            this.description = description;
            modified = true;
        }

        if (status != null) {
            if (LocationStatus.INACTIVE.equals(status)
                    && Boolean.TRUE.equals(this.defaultLocation)) {
                throw new BusinessException("Cannot set default location to inactive");
            }
            this.status = status;
            modified = true;
        }

        if (modified) {
            this.updatedAt = Instant.now();
        }
    }
}

package com.example.productmanager.user.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "phone")
    @Size(max = 20)
    private String phone;

    @Column(name = "email")
    private String email;

    @Column(name = "address")
    @Size(max = 500)
    private String address;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private Instant updatedAt;

    public Customer(User user) {
        this.user = user;
    }

    public void update(
            String fullName,
            String phone,
            String email,
            String address
    ) {
        if (fullName != null && !fullName.isBlank()) {
            this.fullName = fullName;
        }

        if (phone != null && !phone.isBlank()) {
            this.phone = phone;
        }

        if (email != null && !email.isBlank()) {
            this.email = email;
        }

        if (address != null && !address.isBlank()) {
            this.address = address;
        }
    }
}

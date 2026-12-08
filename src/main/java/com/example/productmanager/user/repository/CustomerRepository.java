package com.example.productmanager.user.repository;

import com.example.productmanager.user.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    @EntityGraph(attributePaths = "user")
    Optional<Customer> findById(Long id);

    @EntityGraph(attributePaths = "user")
    Optional<Customer> findByUserId(Long userId);

    @EntityGraph(attributePaths = "user")
    Page<Customer> findAll(Pageable pageable);


}

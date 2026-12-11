package com.example.productmanager.user.service;

import com.example.productmanager.common.exception.ResourceNotFoundException;
import com.example.productmanager.common.utils.PageableValidator;
import com.example.productmanager.user.dto.CustomerResponse;
import com.example.productmanager.user.dto.UpdateCustomerRequest;
import com.example.productmanager.user.entity.Customer;
import com.example.productmanager.user.entity.User;
import com.example.productmanager.user.mapper.CustomerMapper;
import com.example.productmanager.user.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "fullName", "phone", "email", "address", "createdAt", "updatedAt"
    );

    @Transactional
    public void createCustomer(User user) {
        Customer customer = new Customer(user);
        customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return customerMapper.toResponse(customer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse findByUserId(Long userId) {
        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return customerMapper.toResponse(customer);
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> findAll(Pageable pageable) {
        return customerRepository
                .findAll(PageableValidator.validate(pageable, ALLOWED_SORT_FIELDS, 30))
                .map(customerMapper::toResponse);
    }

    @Transactional
    public CustomerResponse updateByUserId(Long userId, UpdateCustomerRequest req) {
        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        customer.update(
                req.fullName(),
                req.phone(),
                req.email(),
                req.address()
        );
        customerRepository.flush();
        return customerMapper.toResponse(customer);
    }
}

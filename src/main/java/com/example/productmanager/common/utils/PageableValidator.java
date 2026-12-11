package com.example.productmanager.common.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
public class PageableValidator {
    public static Pageable validate(
            Pageable pageable,
            final Set<String> allowedOrders,
            int maxPageSize
    ) {
        List<Sort.Order> filteredOrders = pageable.getSort().stream()
                .filter(order -> allowedOrders.contains(order.getProperty()))
                .toList();

        Sort filteredSort = Sort.by(!filteredOrders.isEmpty() ?
                filteredOrders : List.of(Sort.Order.asc("id")));

        int pageSize = (pageable.getPageSize() <= maxPageSize && pageable.getPageSize() > 0) ?
                pageable.getPageSize() : 10;

        return PageRequest.of(
                pageable.getPageNumber(),
                pageSize,
                filteredSort
        );
    }
}

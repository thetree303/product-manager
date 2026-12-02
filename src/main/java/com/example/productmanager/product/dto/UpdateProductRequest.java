package com.example.productmanager.product.dto;

import com.example.productmanager.product.enums.ProductStatus;
import jakarta.validation.constraints.Size;

public record UpdateProductRequest(
        String name,

        @Size(max = 2000)
        String description,

        ProductStatus status
) {
}

package com.example.productmanager.product.dto;

import com.example.productmanager.product.enums.ProductStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateProductRequest(
        @NotNull
        @NotBlank(message = "Product name is required")
        String name,

        @Size(max = 2000)
        String description,

        ProductStatus status,

        @NotNull
        @NotEmpty(message = "Variants cannot be empty")
        @Valid
        List<CreateVariantRequest> variants
) {
}

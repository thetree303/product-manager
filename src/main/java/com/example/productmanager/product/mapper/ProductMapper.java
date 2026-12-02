package com.example.productmanager.product.mapper;

import com.example.productmanager.product.dto.ProductResponse;
import com.example.productmanager.product.dto.UpdateProductResponse;
import com.example.productmanager.product.dto.VariantResponse;
import com.example.productmanager.product.entity.Product;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@NoArgsConstructor
public class ProductMapper {
    public ProductResponse toResponse(
            Product product,
            List<VariantResponse> variants
    ) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getStatus(),
                variants,
                product.getCreatedAt(),
                product.getUpdatedAt(),
                product.getVersion()
        );
    }

    public UpdateProductResponse toUpdateResponse(Product product) {
        return new UpdateProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getUpdatedAt(),
                product.getVersion()
        );
    }
}

package com.example.productmanager.product.mapper;

import com.example.productmanager.product.dto.VariantResponse;
import com.example.productmanager.product.entity.Variant;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class VariantMapper {
    public VariantResponse toResponse(Variant variant) {
        return new VariantResponse(
                variant.getId(),
                variant.getInventoryItem().getId(),
                variant.getSku(),
                variant.getName(),
                variant.getDescription(),
                variant.getPrice(),
                variant.getCreatedAt(),
                variant.getUpdatedAt()
        );
    }
}

package com.example.productmanager.product.service;

import com.example.productmanager.common.exception.DuplicateResourceException;
import com.example.productmanager.common.exception.ResourceNotFoundException;
import com.example.productmanager.location.entity.Location;
import com.example.productmanager.location.repository.LocationRepository;
import com.example.productmanager.product.dto.*;
import com.example.productmanager.product.entity.Product;
import com.example.productmanager.product.entity.Variant;
import com.example.productmanager.product.mapper.ProductMapper;
import com.example.productmanager.product.mapper.VariantMapper;
import com.example.productmanager.product.repository.ProductRepository;
import com.example.productmanager.product.repository.VariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final VariantRepository variantRepository;
    private final LocationRepository locationRepository;

    private final VariantService variantService;

    private final ProductMapper productMapper;
    private final VariantMapper variantMapper;

    @Transactional
    public ProductResponse create(CreateProductRequest req) {
        validatingSku(req.variants());

        Product product = new Product(
                req.name(),
                req.description(),
                req.status()
        );
        Product savedProduct = productRepository.save(product);

        Location defaultLocation = locationRepository.findByDefaultLocationTrue().orElse(null);
        req.variants().forEach(v -> {
            Variant newVariant = variantService.create(savedProduct, defaultLocation, v);
            savedProduct.addVariants(newVariant);
        });

        return productMapper.toResponse(
                savedProduct,
                savedProduct.getVariants().stream()
                        .map(variantMapper::toResponse)
                        .collect(Collectors.toList())
        );
    }

    void validatingSku(List<CreateVariantRequest> variants) {
        Set<String> skuSet = new HashSet<>();
        for (CreateVariantRequest variant : variants) {
            if (!skuSet.add(variant.sku())) {
                throw new DuplicateResourceException("SKU duplicated in variant list");
            }
        }
        List<String> existing = variantRepository.findExistingSkus(
                variants.stream().map(CreateVariantRequest::sku).toList()
        );
        if (!existing.isEmpty()) {
            throw new DuplicateResourceException("One or more SKUs already exist");
        }
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(Pageable pageable) {
        Page<Product> page = productRepository.findAll(pageable);
        if (page.isEmpty()) {
            return page.map(p -> productMapper.toResponse(p, List.of()));
        }

        Collection<Long> productIds = page
                .getContent()
                .stream()
                .map(Product::getId)
                .toList();

        Map<Long, List<VariantResponse>> variantMap = variantRepository
                .findByProductIdIn(productIds)
                .stream()
                .collect(Collectors.groupingBy(
                        v -> v.getProduct().getId(),
                        Collectors.mapping(
                                variantMapper::toResponse,
                                Collectors.toList()
                        )
                ));

        return page.map(p -> {
            return productMapper.toResponse(
                    p,
                    variantMap.getOrDefault(p.getId(), List.of())
            );
        });
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        List<VariantResponse> variants = variantRepository
                .findByProductId(id)
                .stream()
                .map(variantMapper::toResponse)
                .toList();

        return productMapper.toResponse(product, variants);
    }

    @Transactional
    public UpdateProductResponse update(Long id, UpdateProductRequest req) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        product.update(
                req.name(),
                req.description(),
                req.status()
        );
        productRepository.flush();
        return productMapper.toUpdateResponse(product);
    }
}

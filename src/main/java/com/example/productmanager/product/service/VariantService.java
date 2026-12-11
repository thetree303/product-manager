package com.example.productmanager.product.service;

import com.example.productmanager.common.exception.BusinessException;
import com.example.productmanager.common.exception.DuplicateResourceException;
import com.example.productmanager.common.exception.ResourceNotFoundException;
import com.example.productmanager.common.utils.PageableValidator;
import com.example.productmanager.inventory.entity.InventoryItem;
import com.example.productmanager.inventory.service.InventoryItemService;
import com.example.productmanager.location.entity.Location;
import com.example.productmanager.location.repository.LocationRepository;
import com.example.productmanager.product.dto.CreateVariantRequest;
import com.example.productmanager.product.dto.UpdateVariantRequest;
import com.example.productmanager.product.dto.VariantResponse;
import com.example.productmanager.product.entity.Product;
import com.example.productmanager.product.entity.Variant;
import com.example.productmanager.product.enums.ProductStatus;
import com.example.productmanager.product.mapper.VariantMapper;
import com.example.productmanager.product.repository.ProductRepository;
import com.example.productmanager.product.repository.VariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class VariantService {
    private final VariantRepository variantRepository;

    private final InventoryItemService inventoryItemService;
    private final VariantMapper variantMapper;
    private final LocationRepository locationRepository;
    private final ProductRepository productRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "sku", "name", "price", "createdAt", "updatedAt"
    );

    @Transactional
    public Variant create(
            Product product,
            Location defaultLocation,
            CreateVariantRequest req
    ) {
        Variant newVariant = new Variant(
                req.sku(),
                req.name(),
                req.description(),
                req.price(),
                product
        );
        Variant savedVariant = variantRepository.save(newVariant);

        boolean tracked = !Boolean.FALSE.equals(req.tracked());

        InventoryItem savedInventoryItem = inventoryItemService.create(
                savedVariant,
                tracked,
                req.costPrice(),
                defaultLocation
        );
        savedVariant.setInventoryItem(savedInventoryItem);

        return savedVariant;
    }

    @Transactional
    public VariantResponse createIndividual(Long productId, CreateVariantRequest req) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (ProductStatus.ARCHIVED.equals(product.getStatus())) {
            throw new BusinessException("Cannot add variant to archived product");
        }

        if (variantRepository.existsBySku(req.sku())) {
            throw new DuplicateResourceException("SKU already exists");
        }

        Location defaultLocation = locationRepository.findByDefaultLocationTrue()
                .orElse(null);

        Variant variant = create(product, defaultLocation, req);
        return variantMapper.toResponse(variant);
    }

    @Transactional(readOnly = true)
    public Page<VariantResponse> findAll(Pageable pageable) {
        return variantRepository
                .findAll(PageableValidator.validate(
                        pageable,
                        ALLOWED_SORT_FIELDS,
                        30
                ))
                .map(variantMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public VariantResponse findById(Long variantId) {
        Variant res = variantRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found"));
        return variantMapper.toResponse(res);
    }

    @Transactional(readOnly = true)
    public VariantResponse findBySku(String sku) {
        Variant res = variantRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found"));
        return variantMapper.toResponse(res);
    }

    @Transactional()
    public VariantResponse update(Long variantId, UpdateVariantRequest req) {
        Variant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found"));

        if (req.sku() != null
                && !variant.getSku().equals(req.sku())
                && variantRepository.existsBySku(req.sku())
        ) {
            throw new DuplicateResourceException("SKU already exists");
        }

        variant.update(
                req.sku(),
                req.name(),
                req.description(),
                req.price()
        );
        variantRepository.flush();
        return variantMapper.toResponse(variant);
    }


}

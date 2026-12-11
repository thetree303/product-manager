package com.example.productmanager.location.service;

import com.example.productmanager.common.exception.BusinessException;
import com.example.productmanager.common.exception.DuplicateResourceException;
import com.example.productmanager.common.exception.ResourceNotFoundException;
import com.example.productmanager.common.utils.PageableValidator;
import com.example.productmanager.location.dto.CreateLocationRequest;
import com.example.productmanager.location.dto.LocationResponse;
import com.example.productmanager.location.dto.UpdateLocationRequest;
import com.example.productmanager.location.entity.Location;
import com.example.productmanager.location.enums.LocationStatus;
import com.example.productmanager.location.mapper.LocationMapper;
import com.example.productmanager.location.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class LocationService {
    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "code", "name", "status", "createdAt", "updatedAt"
    );

    @Transactional
    public LocationResponse create(CreateLocationRequest req) {
        if (locationRepository.existsByCode(req.code()))
            throw new DuplicateResourceException("Location code already exists");

        boolean isFirstLocation = locationRepository.count() == 0;
        boolean markAsDefault = Boolean.TRUE.equals(req.defaultLocation());
        boolean shouldBeDefault = isFirstLocation || markAsDefault;

        if (shouldBeDefault && !isFirstLocation) {
            unsetCurrentDefaultLocation();
        }

        Location location = new Location(
                req.code(),
                req.name(),
                req.description(),
                shouldBeDefault
        );

        Location savedLocation = locationRepository.save(location);
        return locationMapper.toResponse(savedLocation);
    }

    private void unsetCurrentDefaultLocation() {
        locationRepository.findByDefaultLocationTrue()
                .ifPresent(current -> {
                    current.setDefaultLocation(false);
                    locationRepository.flush();         // Flush de tranh bi loi unique index
                });
    }

    @Transactional(readOnly = true)
    public Page<LocationResponse> findAll(Pageable pageable) {
        return locationRepository
                .findAll(PageableValidator.validate(
                        pageable,
                        ALLOWED_SORT_FIELDS,
                        30
                ))
                .map(locationMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public LocationResponse findById(Long id) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        return locationMapper.toResponse(location);
    }

    @Transactional(readOnly = true)
    public LocationResponse findByCode(String code) {
        Location location = locationRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        return locationMapper.toResponse(location);
    }

    @Transactional
    public LocationResponse update(Long id, UpdateLocationRequest req) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));

        if (req.code() != null
                && !req.code().equals(location.getCode())
                && locationRepository.existsByCode(req.code())) {
            throw new DuplicateResourceException("Location code already exists");
        }

        location.update(
                req.code(),
                req.name(),
                req.description(),
                req.status()
        );
        locationRepository.flush();
        return locationMapper.toResponse(location);
    }

    @Transactional
    public LocationResponse changeDefaultLocation(Long id) {
        Location newDefault = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));

        if (!LocationStatus.ACTIVE.equals(newDefault.getStatus())) {
            throw new BusinessException("Cannot change inactive location to default");
        }

        if (Boolean.TRUE.equals(newDefault.getDefaultLocation())) {
            return locationMapper.toResponse(newDefault);
        }

        unsetCurrentDefaultLocation();
        newDefault.setDefaultLocation(true);
        locationRepository.flush();                 // Flush de tranh bi loi unique index
        return locationMapper.toResponse(newDefault);
    }
}


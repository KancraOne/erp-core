package com.kancraone.erp_core.usecase.impl;

import com.kancraone.erp_core.dto.request.CreateUomRequest;
import com.kancraone.erp_core.dto.request.PaginationRequest;
import com.kancraone.erp_core.dto.request.UpdateUomRequest;
import com.kancraone.erp_core.dto.response.PaginatedResponse;
import com.kancraone.erp_core.dto.response.UomResponse;
import com.kancraone.erp_core.entity.UomEntity;
import com.kancraone.erp_core.exception.BusinessException;
import com.kancraone.erp_core.exception.NotFoundException;
import com.kancraone.erp_core.mapper.UomMapper;
import com.kancraone.erp_core.repository.UomRepository;
import com.kancraone.erp_core.usecase.UomUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UomUseCaseImpl implements UomUseCase {

    private final UomRepository uomRepository;
    private final UomMapper uomMapper;

    @Override
    public UomResponse createUom(CreateUomRequest request) {
        log.info("Creating new UOM with name: {}", request.getUomName());

        // Check if UOM name already exists
        if (uomRepository.existsByUomNameIgnoreCase(request.getUomName())) {
            throw new BusinessException("UOM with name '" + request.getUomName() + "' already exists");
        }

        // Create entity
        UomEntity entity = uomMapper.toEntity(request);
        
        // Save entity
        UomEntity savedEntity = uomRepository.save(entity);
        
        log.info("UOM created successfully with ID: {}", savedEntity.getId());
        return uomMapper.toResponse(savedEntity);
    }

    @Override
    public UomResponse updateUom(Long id, UpdateUomRequest request) {
        log.info("Updating UOM with ID: {}", id);

        // Find existing entity
        UomEntity existingEntity = uomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("UOM not found with ID: " + id));

        // Check if UOM name already exists (excluding current entity)
        if (uomRepository.existsByUomNameIgnoreCaseAndIdNot(request.getUomName(), id)) {
            throw new BusinessException("UOM with name '" + request.getUomName() + "' already exists");
        }

        // Update entity
        uomMapper.updateEntity(existingEntity, request);
        
        // Save updated entity
        UomEntity savedEntity = uomRepository.save(existingEntity);
        
        log.info("UOM updated successfully with ID: {}", savedEntity.getId());
        return uomMapper.toResponse(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public UomResponse getUomById(Long id) {
        log.info("Getting UOM with ID: {}", id);

        UomEntity entity = uomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("UOM not found with ID: " + id));

        return uomMapper.toResponse(entity);
    }

    @Override
    public void deleteUom(Long id) {
        log.info("Deleting UOM with ID: {}", id);

        if (!uomRepository.existsById(id)) {
            throw new NotFoundException("UOM not found with ID: " + id);
        }

        uomRepository.deleteById(id);
        log.info("UOM deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<UomResponse> getAllUoms(PaginationRequest request) {
        log.info("Getting all UOMs with pagination - page: {}, size: {}, search: {}", 
                request.getPage(), request.getSize(), request.getSearch());

        // Create pageable
        Sort sort = createSort(request.getSortBy(), request.getSortDirection());
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

        // Find entities with filters
        Page<UomEntity> entityPage = uomRepository.findAllWithFilters(
                request.getSearch(),
                request.getCreatedBy(),
                pageable
        );

        // Convert to response
        Page<UomResponse> responsePage = entityPage.map(uomMapper::toResponse);

        return PaginatedResponse.<UomResponse>builder()
                .content(responsePage.getContent())
                .page(responsePage.getNumber())
                .size(responsePage.getSize())
                .totalElements(responsePage.getTotalElements())
                .totalPages(responsePage.getTotalPages())
                .first(responsePage.isFirst())
                .last(responsePage.isLast())
                .numberOfElements(responsePage.getNumberOfElements())
                .empty(responsePage.isEmpty())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUomNameExists(String uomName) {
        return uomRepository.existsByUomNameIgnoreCase(uomName);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUomNameExists(String uomName, Long excludeId) {
        return uomRepository.existsByUomNameIgnoreCaseAndIdNot(uomName, excludeId);
    }

    private Sort createSort(String sortBy, String sortDirection) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC;
        
        return Sort.by(direction, sortBy != null ? sortBy : "id");
    }
}

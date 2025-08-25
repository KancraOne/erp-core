package com.kancraone.erp_core.usecase;

import com.kancraone.erp_core.dto.request.CreateUomRequest;
import com.kancraone.erp_core.dto.request.PaginationRequest;
import com.kancraone.erp_core.dto.request.UpdateUomRequest;
import com.kancraone.erp_core.dto.response.PaginatedResponse;
import com.kancraone.erp_core.dto.response.UomResponse;

public interface UomUseCase {

    /**
     * Create new UOM
     */
    UomResponse createUom(CreateUomRequest request);

    /**
     * Update existing UOM
     */
    UomResponse updateUom(Long id, UpdateUomRequest request);

    /**
     * Get UOM by ID
     */
    UomResponse getUomById(Long id);

    /**
     * Delete UOM by ID
     */
    void deleteUom(Long id);

    /**
     * Get all UOMs with pagination and filtering
     */
    PaginatedResponse<UomResponse> getAllUoms(PaginationRequest request);

    /**
     * Check if UOM name exists
     */
    boolean isUomNameExists(String uomName);

    /**
     * Check if UOM name exists excluding specific ID
     */
    boolean isUomNameExists(String uomName, Long excludeId);
}

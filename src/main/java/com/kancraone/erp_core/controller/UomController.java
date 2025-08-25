package com.kancraone.erp_core.controller;

import com.kancraone.erp_core.dto.request.CreateUomRequest;
import com.kancraone.erp_core.dto.request.PaginationRequest;
import com.kancraone.erp_core.dto.request.UpdateUomRequest;
import com.kancraone.erp_core.dto.response.ApiResponse;
import com.kancraone.erp_core.dto.response.PaginatedResponse;
import com.kancraone.erp_core.dto.response.UomResponse;
import com.kancraone.erp_core.usecase.UomUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/uoms")
@RequiredArgsConstructor
@Tag(name = "UOM Management", description = "Unit of Measure CRUD operations")
public class UomController {

    private final UomUseCase uomUseCase;

    @PostMapping
    @Operation(summary = "Create new UOM", description = "Create a new Unit of Measure")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201", 
                    description = "UOM created successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", 
                    description = "Invalid input data",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409", 
                    description = "UOM name already exists",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<UomResponse>> createUom(
            @Valid @RequestBody CreateUomRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Creating UOM: {}", request.getUomName());
        
        UomResponse response = uomUseCase.createUom(request);
        ApiResponse<UomResponse> apiResponse = ApiResponse.success(response, "UOM created successfully");
        apiResponse.setPath(httpRequest.getRequestURI());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update UOM", description = "Update existing Unit of Measure")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", 
                    description = "UOM updated successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", 
                    description = "UOM not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", 
                    description = "Invalid input data",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<UomResponse>> updateUom(
            @Parameter(description = "UOM ID") @PathVariable Long id,
            @Valid @RequestBody UpdateUomRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Updating UOM with ID: {}", id);
        
        UomResponse response = uomUseCase.updateUom(id, request);
        ApiResponse<UomResponse> apiResponse = ApiResponse.success(response, "UOM updated successfully");
        apiResponse.setPath(httpRequest.getRequestURI());
        
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get UOM by ID", description = "Retrieve Unit of Measure by ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", 
                    description = "UOM found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", 
                    description = "UOM not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<UomResponse>> getUomById(
            @Parameter(description = "UOM ID") @PathVariable Long id,
            HttpServletRequest httpRequest) {
        
        log.info("Getting UOM with ID: {}", id);
        
        UomResponse response = uomUseCase.getUomById(id);
        ApiResponse<UomResponse> apiResponse = ApiResponse.success(response, "UOM retrieved successfully");
        apiResponse.setPath(httpRequest.getRequestURI());
        
        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete UOM", description = "Delete Unit of Measure by ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", 
                    description = "UOM deleted successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", 
                    description = "UOM not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<Void>> deleteUom(
            @Parameter(description = "UOM ID") @PathVariable Long id,
            HttpServletRequest httpRequest) {
        
        log.info("Deleting UOM with ID: {}", id);
        
        uomUseCase.deleteUom(id);
        ApiResponse<Void> apiResponse = ApiResponse.success(null, "UOM deleted successfully");
        apiResponse.setPath(httpRequest.getRequestURI());
        
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping
    @Operation(summary = "Get all UOMs", description = "Get paginated list of Units of Measure with filtering")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", 
                    description = "UOMs retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<PaginatedResponse<UomResponse>>> getAllUoms(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "asc") String sortDirection,
            @Parameter(description = "Search keyword") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by active status") @RequestParam(required = false) Boolean active,
            @Parameter(description = "Filter by created by") @RequestParam(required = false) String createdBy,
            @Parameter(description = "Filter start date (YYYY-MM-DD)") @RequestParam(required = false) String startDate,
            @Parameter(description = "Filter end date (YYYY-MM-DD)") @RequestParam(required = false) String endDate,
            HttpServletRequest httpRequest) {
        
        log.info("Getting all UOMs - page: {}, size: {}, search: {}", page, size, search);
        
        PaginationRequest request = PaginationRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .search(search)
                .active(active)
                .createdBy(createdBy)
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        PaginatedResponse<UomResponse> response = uomUseCase.getAllUoms(request);
        ApiResponse<PaginatedResponse<UomResponse>> apiResponse = ApiResponse.success(response, "UOMs retrieved successfully");
        apiResponse.setPath(httpRequest.getRequestURI());
        
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/check-name")
    @Operation(summary = "Check UOM name", description = "Check if UOM name already exists")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", 
                    description = "Check completed",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<Boolean>> checkUomName(
            @Parameter(description = "UOM name to check") @RequestParam String uomName,
            @Parameter(description = "Exclude UOM ID from check") @RequestParam(required = false) Long excludeId,
            HttpServletRequest httpRequest) {
        
        log.info("Checking UOM name: {}, excludeId: {}", uomName, excludeId);
        
        boolean exists = excludeId != null 
                ? uomUseCase.isUomNameExists(uomName, excludeId)
                : uomUseCase.isUomNameExists(uomName);
        
        ApiResponse<Boolean> apiResponse = ApiResponse.success(exists, "UOM name check completed");
        apiResponse.setPath(httpRequest.getRequestURI());
        
        return ResponseEntity.ok(apiResponse);
    }
}

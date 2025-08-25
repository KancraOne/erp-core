package com.kancraone.erp_core.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Global pagination and filtering request")
public class PaginationRequest {

    @Min(value = 0, message = "Page must be non-negative")
    @Schema(description = "Page number (0-based)", example = "0", defaultValue = "0")
    @Builder.Default
    private Integer page = 0;

    @Min(value = 1, message = "Size must be positive")
    @Max(value = 100, message = "Size must not exceed 100")
    @Schema(description = "Page size", example = "10", defaultValue = "10")
    @Builder.Default
    private Integer size = 10;

    @Schema(description = "Sort field", example = "id")
    @Builder.Default
    private String sortBy = "id";

    @Schema(description = "Sort direction", example = "asc", allowableValues = {"asc", "desc"})
    @Builder.Default
    private String sortDirection = "asc";

    @Schema(description = "Search keyword", example = "kilogram")
    private String search;

    @Schema(description = "Filter by active status", example = "true")
    private Boolean active;

    @Schema(description = "Filter by created by", example = "admin")
    private String createdBy;

    @Schema(description = "Filter start date (YYYY-MM-DD)", example = "2024-01-01")
    private String startDate;

    @Schema(description = "Filter end date (YYYY-MM-DD)", example = "2024-12-31")
    private String endDate;
}

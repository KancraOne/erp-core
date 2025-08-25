package com.kancraone.erp_core.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response DTO for UOM")
public class UomResponse {

    @Schema(description = "UOM ID", example = "1")
    private Long id;

    @Schema(description = "UOM name", example = "Kilogram")
    private String uomName;

    @Schema(description = "UOM description", example = "Unit for measuring weight")
    private String uomDescription;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "User who created the record")
    private String createdBy;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

    @Schema(description = "User who last updated the record")
    private String updatedBy;
}

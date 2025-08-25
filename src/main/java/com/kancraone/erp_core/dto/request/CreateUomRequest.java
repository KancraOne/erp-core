package com.kancraone.erp_core.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request DTO for creating UOM")
public class CreateUomRequest {

    @NotBlank(message = "UOM name is required")
    @Size(max = 100, message = "UOM name must not exceed 100 characters")
    @Schema(description = "UOM name", example = "Kilogram")
    private String uomName;

    @Size(max = 500, message = "UOM description must not exceed 500 characters")
    @Schema(description = "UOM description", example = "Unit for measuring weight")
    private String uomDescription;
}

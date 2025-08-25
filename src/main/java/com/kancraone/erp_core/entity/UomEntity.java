package com.kancraone.erp_core.entity;

import com.kancraone.erp_core.entity.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "uoms")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Unit of Measure Entity")
public class UomEntity extends BaseEntity {

    @NotBlank(message = "UOM name is required")
    @Size(max = 100, message = "UOM name must not exceed 100 characters")
    @Column(name = "uom_name", nullable = false, length = 100, unique = true)
    @Schema(description = "UOM name", example = "Kilogram", required = true)
    private String uomName;

    @Size(max = 500, message = "UOM description must not exceed 500 characters")
    @Column(name = "uom_description", length = 500)
    @Schema(description = "UOM description", example = "Unit for measuring weight")
    private String uomDescription;
}

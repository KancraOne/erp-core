package com.kancraone.erp_core.mapper;

import com.kancraone.erp_core.dto.request.CreateUomRequest;
import com.kancraone.erp_core.dto.request.UpdateUomRequest;
import com.kancraone.erp_core.dto.response.UomResponse;
import com.kancraone.erp_core.entity.UomEntity;
import org.springframework.stereotype.Component;

@Component
public class UomMapper {

    public UomEntity toEntity(CreateUomRequest request) {
        if (request == null) {
            return null;
        }

        return UomEntity.builder()
                .uomName(request.getUomName())
                .uomDescription(request.getUomDescription())
                .build();
    }

    public UomResponse toResponse(UomEntity entity) {
        if (entity == null) {
            return null;
        }

        return UomResponse.builder()
                .id(entity.getId())
                .uomName(entity.getUomName())
                .uomDescription(entity.getUomDescription())
                .createdAt(entity.getCreatedAt())
                .createdBy(entity.getCreatedBy())
                .updatedAt(entity.getUpdatedAt())
                .updatedBy(entity.getUpdatedBy())
                .build();
    }

    public void updateEntity(UomEntity entity, UpdateUomRequest request) {
        if (entity == null || request == null) {
            return;
        }

        entity.setUomName(request.getUomName());
        entity.setUomDescription(request.getUomDescription());
    }
}

package com.kancraone.erp_core.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Paginated response wrapper")
public class PaginatedResponse<T> {

    @Schema(description = "List of data")
    private List<T> content;

    @Schema(description = "Current page number")
    private int page;

    @Schema(description = "Page size")
    private int size;

    @Schema(description = "Total elements")
    private long totalElements;

    @Schema(description = "Total pages")
    private int totalPages;

    @Schema(description = "Is first page")
    private boolean first;

    @Schema(description = "Is last page")
    private boolean last;

    @Schema(description = "Number of elements in current page")
    private int numberOfElements;

    @Schema(description = "Is empty")
    private boolean empty;
}

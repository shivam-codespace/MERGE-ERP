package com.mergeerp.studentservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Paginated response")
public class PaginatedResponse<T> {

    @Schema(description = "Content list")
    private List<T> content;

    @Schema(description = "Current page number", example = "0")
    private int page;

    @Schema(description = "Page size", example = "20")
    private int size;

    @Schema(description = "Total elements", example = "100")
    private long totalElements;

    @Schema(description = "Total pages", example = "5")
    private int totalPages;

    @Schema(description = "Is first page", example = "true")
    private boolean first;

    @Schema(description = "Is last page", example = "false")
    private boolean last;

    @Schema(description = "Has next page", example = "true")
    private boolean hasNext;

    @Schema(description = "Has previous page", example = "false")
    private boolean hasPrevious;

    public static <T> PaginatedResponse<T> from(Page<T> page) {
        return PaginatedResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
}

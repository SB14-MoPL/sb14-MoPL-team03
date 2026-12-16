package com.sprint.mopl.global.common;

import java.util.List;
import java.util.UUID;

/** MoPL OpenAPI 커서 페이지네이션 공통 응답. */
public record CursorPageResponse<T>(
        List<T> data,
        String nextCursor,
        UUID nextIdAfter,
        boolean hasNext,
        long totalCount,
        String sortBy,
        SortDirection sortDirection) {

    public static <T> CursorPageResponse<T> of(
            List<T> data,
            String nextCursor,
            UUID nextIdAfter,
            boolean hasNext,
            long totalCount,
            String sortBy,
            SortDirection sortDirection) {
        return new CursorPageResponse<>(
                data,
                hasNext ? nextCursor : null,
                hasNext ? nextIdAfter : null,
                hasNext,
                totalCount,
                sortBy,
                sortDirection);
    }
}

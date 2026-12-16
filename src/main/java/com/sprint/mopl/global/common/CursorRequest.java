package com.sprint.mopl.global.common;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * 커서 페이지네이션 공통 요청 파라미터.
 *
 * <p>{@code sortBy}는 API마다 허용 값이 달라 각 모듈의 요청 DTO에서 따로 받는다.
 */
public record CursorRequest(
        String cursor,
        UUID idAfter,
        @NotNull @Min(1) @Max(100) Integer limit,
        @NotNull SortDirection sortDirection) {}

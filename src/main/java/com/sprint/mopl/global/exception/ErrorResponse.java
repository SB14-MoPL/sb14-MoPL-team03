package com.sprint.mopl.global.exception;

import java.util.Map;

/** MoPL OpenAPI ErrorResponse 계약 (exceptionName, message, details). */
public record ErrorResponse(String exceptionName, String message, Map<String, String> details) {

    public static ErrorResponse of(String exceptionName, String message, Map<String, String> details) {
        return new ErrorResponse(exceptionName, message, details == null ? Map.of() : details);
    }
}

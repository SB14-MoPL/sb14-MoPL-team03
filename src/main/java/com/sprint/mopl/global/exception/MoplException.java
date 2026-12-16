package com.sprint.mopl.global.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Getter;

/** 공통 도메인 예외 기반 클래스. 직접 던지거나 도메인별 하위 예외가 상속하고 ErrorCode 구현체를 전달해 사용한다. */
@Getter
public class MoplException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Map<String, String> details;

    public MoplException(ErrorCode errorCode) {
        this(errorCode, Map.of());
    }

    public MoplException(ErrorCode errorCode, Map<String, String> details) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.details = details == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(details));
    }

    public MoplException(ErrorCode errorCode, Map<String, String> details, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.details = details == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(details));
    }
}

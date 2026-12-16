package com.sprint.mopl.global.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("BusinessException은 ErrorCode 상태와 details를 ErrorResponse로 반환한다")
    void handleBusinessException() {
        BusinessException ex = new BusinessException(CommonErrorCode.RESOURCE_NOT_FOUND, Map.of("id", "abc"));

        ResponseEntity<ErrorResponse> response = handler.handleBusinessException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().exceptionName()).isEqualTo("BusinessException");
        assertThat(response.getBody().message()).isEqualTo(CommonErrorCode.RESOURCE_NOT_FOUND.getMessage());
        assertThat(response.getBody().details()).containsEntry("id", "abc");
    }

    @Test
    @DisplayName("5xx BusinessException은 cause를 포함해 500 응답을 반환한다")
    void handleServerBusinessException() {
        BusinessException ex =
                new BusinessException(CommonErrorCode.INTERNAL_SERVER_ERROR, null, new IllegalStateException("boom"));

        ResponseEntity<ErrorResponse> response = handler.handleBusinessException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().details()).isEmpty();
        assertThat(ex.getCause()).isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("단일 인자 BusinessException은 빈 details로 생성된다")
    void businessExceptionWithoutDetails() {
        BusinessException ex = new BusinessException(CommonErrorCode.UNAUTHORIZED);
        assertThat(ex.getErrorCode()).isEqualTo(CommonErrorCode.UNAUTHORIZED);
        assertThat(ex.getDetails()).isEmpty();
    }

    @Test
    @DisplayName("AuthenticationException은 401, AccessDeniedException은 403을 반환한다")
    void handleSecurityExceptions() {
        ResponseEntity<ErrorResponse> unauth =
                handler.handleAuthenticationException(new BadCredentialsException("bad credentials"));
        assertThat(unauth.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(unauth.getBody()).isNotNull();
        assertThat(unauth.getBody().message()).isEqualTo(CommonErrorCode.UNAUTHORIZED.getMessage());

        ResponseEntity<ErrorResponse> denied = handler.handleAccessDeniedException(new AccessDeniedException("denied"));
        assertThat(denied.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(denied.getBody()).isNotNull();
        assertThat(denied.getBody().message()).isEqualTo(CommonErrorCode.FORBIDDEN.getMessage());
    }

    @Test
    @DisplayName("잘못된 요청 본문 예외는 400 응답을 반환한다")
    void handleBadRequest() {
        HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);

        ResponseEntity<ErrorResponse> response = handler.handleBadRequest(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo(CommonErrorCode.INVALID_REQUEST.getMessage());
    }

    @Test
    @DisplayName("Bean Validation 실패 시 필드·클래스 오류 메시지를 details에 담아 400을 반환한다")
    void handleValidation() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "req");
        bindingResult.addError(new FieldError("req", "email", "이메일 형식이 올바르지 않습니다."));
        bindingResult.addError(new FieldError("req", "name", null));
        bindingResult.addError(new ObjectError("req", "기간이 올바르지 않습니다."));
        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(mock(MethodParameter.class), bindingResult);

        ResponseEntity<ErrorResponse> response = handler.handleValidation(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().details())
                .containsEntry("email", "이메일 형식이 올바르지 않습니다.")
                .containsEntry("name", "invalid")
                .containsEntry("req", "기간이 올바르지 않습니다.");
    }

    @Test
    @DisplayName("ConstraintViolationException은 400과 위반 필드를 반환한다")
    void handleConstraintViolation() {
        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("limit");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("1 이상이어야 합니다.");

        ResponseEntity<ErrorResponse> response =
                handler.handleConstraintViolation(new ConstraintViolationException(Set.of(violation)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().details()).containsEntry("limit", "1 이상이어야 합니다.");
    }

    @Test
    @DisplayName("동시성 예외는 409 응답을 반환한다")
    void handleConcurrencyFailure() {
        ResponseEntity<ErrorResponse> response =
                handler.handleConcurrencyFailure(new OptimisticLockingFailureException("conflict"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo(CommonErrorCode.CONCURRENCY_CONFLICT.getMessage());
    }

    @Test
    @DisplayName("SSE 비동기 타임아웃·연결 종료는 JSON 본문 없이 정상 종료한다")
    void handleAsyncDisconnect() {
        ResponseEntity<Void> timeout = handler.handleAsyncDisconnect(new AsyncRequestTimeoutException());
        assertThat(timeout.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(timeout.getBody()).isNull();

        ResponseEntity<Void> disconnected =
                handler.handleAsyncDisconnect(new AsyncRequestNotUsableException("broken pipe"));
        assertThat(disconnected.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(disconnected.getBody()).isNull();
    }

    @Test
    @DisplayName("Spring ErrorResponse 예외(401·403·404·405)는 원래 HTTP 상태와 대응 메시지를 유지한다")
    void handleSpringWebErrorResponse() {
        ResponseEntity<ErrorResponse> r401 =
                handler.handleException(new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        assertThat(r401.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(r401.getBody()).isNotNull();
        assertThat(r401.getBody().message()).isEqualTo(CommonErrorCode.UNAUTHORIZED.getMessage());

        ResponseEntity<ErrorResponse> r403 = handler.handleException(new ResponseStatusException(HttpStatus.FORBIDDEN));
        assertThat(r403.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(r403.getBody()).isNotNull();
        assertThat(r403.getBody().message()).isEqualTo(CommonErrorCode.FORBIDDEN.getMessage());

        NoResourceFoundException notFound = new NoResourceFoundException(HttpMethod.GET, "/missing", "missing");
        assertThat(handler.handleException(notFound).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        HttpRequestMethodNotSupportedException notAllowed = new HttpRequestMethodNotSupportedException("DELETE");
        assertThat(handler.handleException(notAllowed).getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Test
    @DisplayName("처리되지 않은 일반 예외는 500 응답을 반환한다")
    void handleUnexpectedException() {
        ResponseEntity<ErrorResponse> response = handler.handleException(new RuntimeException("unexpected"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().exceptionName()).isEqualTo("RuntimeException");
    }
}

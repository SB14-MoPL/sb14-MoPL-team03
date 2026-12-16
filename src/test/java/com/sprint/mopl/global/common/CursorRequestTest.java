package com.sprint.mopl.global.common;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CursorRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    @DisplayName("첫 페이지 요청은 cursor와 idAfter 없이 limit과 sortDirection만으로 유효하다")
    void firstPage() {
        CursorRequest request = new CursorRequest(null, null, 10, SortDirection.DESCENDING);

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    @DisplayName("다음 페이지 요청은 cursor와 idAfter를 함께 담아 유효하다")
    void nextPage() {
        CursorRequest request = new CursorRequest("item4", UUID.randomUUID(), 10, SortDirection.DESCENDING);

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    @DisplayName("limit이 없으면 검증에 실패한다")
    void limitNull() {
        CursorRequest request = new CursorRequest(null, null, null, SortDirection.DESCENDING);

        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("limit");
    }

    @Test
    @DisplayName("limit이 1보다 작으면 검증에 실패한다")
    void limitZero() {
        CursorRequest request = new CursorRequest(null, null, 0, SortDirection.DESCENDING);

        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("limit");
    }

    @Test
    @DisplayName("sortDirection이 없으면 검증에 실패한다")
    void sortDirectionNull() {
        CursorRequest request = new CursorRequest(null, null, 10, null);

        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("sortDirection");
    }
}

package com.sprint.mopl.global.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GlobalCommonTest {

    static class SampleEntity extends BaseSoftDeleteEntity {}

    @Test
    @DisplayName("CursorPageResponse는 hasNext가 false면 nextCursor와 nextIdAfter를 null로 반환한다")
    void cursorPageResponseClearsCursorWhenNoNext() {
        UUID id = UUID.randomUUID();

        CursorPageResponse<String> hasMore =
                CursorPageResponse.of(List.of("a"), "cursor1", id, true, 10L, "createdAt", SortDirection.DESCENDING);
        assertThat(hasMore.nextCursor()).isEqualTo("cursor1");
        assertThat(hasMore.nextIdAfter()).isEqualTo(id);
        assertThat(hasMore.hasNext()).isTrue();

        CursorPageResponse<String> lastPage =
                CursorPageResponse.of(List.of("a"), "cursor1", id, false, 1L, "createdAt", SortDirection.ASCENDING);
        assertThat(lastPage.nextCursor()).isNull();
        assertThat(lastPage.nextIdAfter()).isNull();
        assertThat(lastPage.hasNext()).isFalse();
    }

    @Test
    @DisplayName("BaseSoftDeleteEntity는 최초 delete 호출 시 deletedAt을 설정하고 중복 호출 시 유지한다")
    void softDeleteIdempotent() {
        SampleEntity entity = new SampleEntity();
        assertThat(entity.isDeleted()).isFalse();

        entity.delete();
        assertThat(entity.isDeleted()).isTrue();
        var firstDeletedAt = entity.getDeletedAt();

        entity.delete();
        assertThat(entity.getDeletedAt()).isEqualTo(firstDeletedAt);
    }
}

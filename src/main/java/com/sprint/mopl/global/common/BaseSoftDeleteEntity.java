package com.sprint.mopl.global.common;

import jakarta.persistence.MappedSuperclass;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 논리 삭제(soft delete)가 필요한 엔티티의 공통 부모. */
@Getter
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class BaseSoftDeleteEntity extends BaseEntity {

    private Instant deletedAt;

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void delete() {
        if (this.deletedAt == null) {
            this.deletedAt = Instant.now();
        }
    }
}

package com.priyansu.user.model.entity.embedded;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;

import java.time.LocalDateTime;

@MappedSuperclass @Getter
public class BaseEntity {

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    private void atSave() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    private void atUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}

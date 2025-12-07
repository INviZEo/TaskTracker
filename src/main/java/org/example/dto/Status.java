package org.example.dto;

import lombok.Getter;

@Getter
public enum Status {
    TODO(1),
    IN_PROGRESS(2),
    DONE(3);

    private final int order;

    Status(int order) {
        this.order = order;
    }
}

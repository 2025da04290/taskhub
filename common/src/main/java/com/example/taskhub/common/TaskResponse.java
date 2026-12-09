package com.example.taskhub.common;

import java.time.Instant;

/** Task as returned by the API. */
public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Instant createdAt,
        Instant updatedAt) {
}

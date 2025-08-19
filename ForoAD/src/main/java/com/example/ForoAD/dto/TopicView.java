package com.example.ForoAD.dto;

import com.example.ForoAD.entity.Topic;
import com.example.ForoAD.entity.TopicStatus;

import java.time.Instant;

public record TopicView(
        Long id,
        String title,
        String message,
        String course,
        TopicStatus status,
        Instant createdAt,
        Long authorId,
        String authorEmail
) {
    public static TopicView from(Topic t) {
        return new TopicView(
                t.getId(),
                t.getTitle(),
                t.getMessage(),
                t.getCourse(),
                t.getStatus(),
                t.getCreatedAt(),
                t.getAuthor().getId(),
                t.getAuthor().getEmail()
        );
    }
}

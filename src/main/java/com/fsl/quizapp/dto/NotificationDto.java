package com.fsl.quizapp.dto;

import java.time.Instant;

public record NotificationDto(
        Long id,
        Long attemptId,
        String userName,
        String userEmail,
        String quizTitle,
        String scoreSummary,
        double percentageScore,
        String feedbackMessage,
        String status,
        String errorMessage,
        Instant createdAt,
        Instant sentAt,
        Instant failedAt
) {
}

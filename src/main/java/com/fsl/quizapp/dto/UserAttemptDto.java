package com.fsl.quizapp.dto;

import java.time.Instant;

public record UserAttemptDto(
        Long attemptId,
        Long quizId,
        String quizTitle,
        String status,
        Instant startedAt,
        Instant completedAt,
        int scoreCorrect,
        int totalQuestions,
        double percentageScore,
        String feedbackMessage
) {
}

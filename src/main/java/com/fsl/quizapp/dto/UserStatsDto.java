package com.fsl.quizapp.dto;

import java.time.Instant;

public record UserStatsDto(
        Long userId,
        long totalAttempts,
        long completedAttempts,
        double averageScore,
        double bestScore,
        Instant latestAttemptTimestamp
) {
}

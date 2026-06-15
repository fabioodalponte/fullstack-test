package com.fsl.quizapp.dto;

import java.time.Instant;
import java.util.List;

public record AttemptResultDto(
        Long attemptId,
        Long userId,
        Long quizId,
        String quizTitle,
        Instant completedAt,
        int scoreCorrect,
        int totalQuestions,
        double percentage,
        String feedback,
        List<QuestionResultDto> questions
) {
}

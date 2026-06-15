package com.fsl.quizapp.dto;

import java.time.Instant;

public record AttemptQuizResponse(
        Long attemptId,
        Long userId,
        Long quizId,
        String status,
        Instant startedAt,
        QuizDetailDto quiz
) {
}

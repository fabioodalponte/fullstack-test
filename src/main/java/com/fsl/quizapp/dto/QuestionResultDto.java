package com.fsl.quizapp.dto;

public record QuestionResultDto(
        Long questionId,
        String selectedAnswer,
        boolean correct,
        String explanation
) {
}

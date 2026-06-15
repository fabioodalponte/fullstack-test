package com.fsl.quizapp.dto;

import java.util.List;

public record QuizDetailDto(Long id, String title, String description, List<QuestionDto> questions) {
}

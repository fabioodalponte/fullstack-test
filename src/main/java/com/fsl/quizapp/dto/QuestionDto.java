package com.fsl.quizapp.dto;

import java.util.List;

public record QuestionDto(Long id, String text, List<OptionDto> options) {
}

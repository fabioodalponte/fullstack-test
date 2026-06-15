package com.fsl.quizapp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateQuestionRequest(
        @NotBlank String text,
        @NotEmpty @Size(min = 2) List<@Valid CreateOptionRequest> options,
        @NotBlank String correctAnswer,
        @NotBlank String explanation
) {
}

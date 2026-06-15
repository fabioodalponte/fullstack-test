package com.fsl.quizapp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CreateQuizRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotEmpty List<@Valid CreateQuestionRequest> questions
) {
}

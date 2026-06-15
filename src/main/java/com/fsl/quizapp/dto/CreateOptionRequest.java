package com.fsl.quizapp.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateOptionRequest(
        @NotBlank String labelKey,
        @NotBlank String text
) {
}

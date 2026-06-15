package com.fsl.quizapp.controller;

import com.fsl.quizapp.dto.AttemptQuizResponse;
import com.fsl.quizapp.dto.CreateQuizRequest;
import com.fsl.quizapp.dto.QuizDetailDto;
import com.fsl.quizapp.dto.QuizSummaryDto;
import com.fsl.quizapp.dto.StartAttemptRequest;
import com.fsl.quizapp.service.AttemptService;
import com.fsl.quizapp.service.QuizService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {
    private final QuizService quizService;
    private final AttemptService attemptService;

    public QuizController(QuizService quizService, AttemptService attemptService) {
        this.quizService = quizService;
        this.attemptService = attemptService;
    }

    @GetMapping
    public List<QuizSummaryDto> listQuizzes() {
        return quizService.listQuizzes();
    }

    @GetMapping("/{quizId}")
    public QuizDetailDto getQuiz(@PathVariable Long quizId) {
        return quizService.getQuiz(quizId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuizDetailDto createQuiz(@Valid @RequestBody CreateQuizRequest request) {
        return quizService.createQuiz(request);
    }

    @PostMapping("/{quizId}/attempts")
    @ResponseStatus(HttpStatus.CREATED)
    public AttemptQuizResponse startAttempt(@PathVariable Long quizId, @Valid @RequestBody StartAttemptRequest request) {
        return attemptService.startAttempt(quizId, request);
    }
}

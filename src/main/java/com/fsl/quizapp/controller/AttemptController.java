package com.fsl.quizapp.controller;

import com.fsl.quizapp.dto.AttemptResultDto;
import com.fsl.quizapp.dto.NotificationDto;
import com.fsl.quizapp.dto.SubmitAttemptRequest;
import com.fsl.quizapp.service.AttemptService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/attempts")
public class AttemptController {
    private final AttemptService attemptService;

    public AttemptController(AttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @PostMapping("/{attemptId}/submit")
    public AttemptResultDto submitAttempt(@PathVariable Long attemptId, @Valid @RequestBody SubmitAttemptRequest request) {
        return attemptService.submitAttempt(attemptId, request);
    }

    @GetMapping("/{attemptId}/results")
    public AttemptResultDto getResults(@PathVariable Long attemptId) {
        return attemptService.getResults(attemptId);
    }

    @GetMapping("/{attemptId}/notification")
    public NotificationDto getNotification(@PathVariable Long attemptId) {
        return attemptService.getNotification(attemptId);
    }
}

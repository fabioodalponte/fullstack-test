package com.fsl.quizapp.controller;

import com.fsl.quizapp.dto.UserAttemptDto;
import com.fsl.quizapp.dto.UserStatsDto;
import com.fsl.quizapp.service.AttemptService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final AttemptService attemptService;

    public UserController(AttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @GetMapping("/{userId}/attempts")
    public List<UserAttemptDto> getAttempts(@PathVariable Long userId) {
        return attemptService.getUserAttempts(userId);
    }

    @GetMapping("/{userId}/stats")
    public UserStatsDto getStats(@PathVariable Long userId) {
        return attemptService.getUserStats(userId);
    }
}

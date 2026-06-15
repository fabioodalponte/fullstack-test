package com.fsl.quizapp.service;

import org.springframework.stereotype.Service;

@Service
public class FeedbackService {
    public String calculate(double percentageScore) {
        if (percentageScore >= 80.0) {
            return "Good job! You're getting there!";
        }
        if (percentageScore >= 60.0) {
            return "Nice effort. Review the missed concepts and try again.";
        }
        return "Keep practicing. Focus on the explanations and retake the quiz.";
    }
}

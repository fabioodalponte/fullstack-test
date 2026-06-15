package com.fsl.quizapp.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FeedbackServiceTest {
    private final FeedbackService feedbackService = new FeedbackService();

    @Test
    void returnsPositiveFeedbackForEightyPercentOrHigher() {
        assertThat(feedbackService.calculate(80.0)).isEqualTo("Good job! You're getting there!");
    }

    @Test
    void returnsReviewFeedbackForSixtyToSeventyNinePercent() {
        assertThat(feedbackService.calculate(79.0)).isEqualTo("Nice effort. Review the missed concepts and try again.");
    }

    @Test
    void returnsPracticeFeedbackBelowSixtyPercent() {
        assertThat(feedbackService.calculate(59.0)).isEqualTo("Keep practicing. Focus on the explanations and retake the quiz.");
    }
}

package com.fsl.quizapp.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fsl.quizapp.dto.AnswerRequest;
import com.fsl.quizapp.dto.AttemptQuizResponse;
import com.fsl.quizapp.dto.AttemptResultDto;
import com.fsl.quizapp.dto.NotificationDto;
import com.fsl.quizapp.dto.QuestionDto;
import com.fsl.quizapp.dto.QuizDetailDto;
import com.fsl.quizapp.dto.StartAttemptRequest;
import com.fsl.quizapp.dto.SubmitAttemptRequest;
import com.fsl.quizapp.entity.NotificationStatus;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AttemptWorkflowIntegrationTest {
    @Autowired
    private QuizService quizService;
    @Autowired
    private AttemptService attemptService;

    @Test
    void notificationIsTriggeredAfterSuccessfulSubmission() {
        QuizDetailDto quiz = quizService.listQuizzes().stream()
                .findFirst()
                .map(summary -> quizService.getQuiz(summary.id()))
                .orElseThrow();
        AttemptQuizResponse attempt = attemptService.startAttempt(quiz.id(), new StartAttemptRequest("Ada", "ada@example.com"));

        AttemptResultDto result = attemptService.submitAttempt(attempt.attemptId(), new SubmitAttemptRequest(answers(quiz, "A")));

        assertThat(result.attemptId()).isEqualTo(attempt.attemptId());
        assertThat(result.totalQuestions()).isEqualTo(5);
        NotificationDto notification = waitForNotification(attempt.attemptId(), NotificationStatus.SENT.name());
        assertThat(notification.status()).isEqualTo(NotificationStatus.SENT.name());
    }

    @Test
    void notificationFailureDoesNotBreakSubmissionAndIsTracked() {
        QuizDetailDto quiz = quizService.listQuizzes().stream()
                .findFirst()
                .map(summary -> quizService.getQuiz(summary.id()))
                .orElseThrow();
        AttemptQuizResponse attempt = attemptService.startAttempt(quiz.id(), new StartAttemptRequest("Fail Case", "fail-notification@example.com"));

        AttemptResultDto result = attemptService.submitAttempt(attempt.attemptId(), new SubmitAttemptRequest(answers(quiz, "A")));

        assertThat(result.attemptId()).isEqualTo(attempt.attemptId());
        NotificationDto notification = waitForNotification(attempt.attemptId(), NotificationStatus.FAILED.name());
        assertThat(notification.status()).isEqualTo(NotificationStatus.FAILED.name());
        assertThat(notification.errorMessage()).contains("Mock notification failure");
    }

    private List<AnswerRequest> answers(QuizDetailDto quiz, String selectedOption) {
        return quiz.questions().stream()
                .map(QuestionDto::id)
                .map(questionId -> new AnswerRequest(questionId, selectedOption))
                .toList();
    }

    private NotificationDto waitForNotification(Long attemptId, String expectedStatus) {
        long deadline = System.currentTimeMillis() + 3000;
        NotificationDto latest = null;
        while (System.currentTimeMillis() < deadline) {
            latest = attemptService.getNotification(attemptId);
            if (expectedStatus.equals(latest.status())) {
                return latest;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(ex);
            }
        }
        return latest;
    }
}

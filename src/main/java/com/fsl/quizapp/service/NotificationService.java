package com.fsl.quizapp.service;

import com.fsl.quizapp.entity.Notification;
import com.fsl.quizapp.entity.NotificationStatus;
import com.fsl.quizapp.entity.QuizAttempt;
import com.fsl.quizapp.repository.NotificationRepository;
import java.time.Instant;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public Notification createPending(QuizAttempt attempt) {
        Notification notification = new Notification();
        notification.setAttempt(attempt);
        notification.setUserName(attempt.getUser().getName());
        notification.setUserEmail(attempt.getUser().getEmail());
        notification.setQuizTitle(attempt.getQuiz().getTitle());
        notification.setScoreSummary(attempt.getScoreCorrect() + "/" + attempt.getTotalQuestions());
        notification.setPercentageScore(attempt.getPercentageScore());
        notification.setFeedbackMessage(attempt.getFeedbackMessage());
        notification.setStatus(NotificationStatus.PENDING);
        notification.setCreatedAt(Instant.now());
        return notificationRepository.save(notification);
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void sendAsync(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElseThrow();
        try {
            sendMockEmail(notification);
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(Instant.now());
        } catch (RuntimeException ex) {
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(ex.getMessage());
            notification.setFailedAt(Instant.now());
        }
        notificationRepository.save(notification);
    }

    private void sendMockEmail(Notification notification) {
        if (notification.getUserEmail().contains("fail-notification")) {
            throw new IllegalStateException("Mock notification failure requested by email address");
        }
    }
}

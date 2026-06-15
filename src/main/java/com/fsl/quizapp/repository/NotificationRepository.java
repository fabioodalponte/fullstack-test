package com.fsl.quizapp.repository;

import com.fsl.quizapp.entity.Notification;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Optional<Notification> findByAttemptId(Long attemptId);
}

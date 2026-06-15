package com.fsl.quizapp.repository;

import com.fsl.quizapp.entity.AnswerSubmission;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerSubmissionRepository extends JpaRepository<AnswerSubmission, Long> {
    List<AnswerSubmission> findByAttemptId(Long attemptId);
    void deleteByAttemptId(Long attemptId);
}

package com.fsl.quizapp.service;

import com.fsl.quizapp.dto.AnswerRequest;
import com.fsl.quizapp.dto.AttemptQuizResponse;
import com.fsl.quizapp.dto.AttemptResultDto;
import com.fsl.quizapp.dto.NotificationDto;
import com.fsl.quizapp.dto.QuestionResultDto;
import com.fsl.quizapp.dto.StartAttemptRequest;
import com.fsl.quizapp.dto.SubmitAttemptRequest;
import com.fsl.quizapp.dto.UserAttemptDto;
import com.fsl.quizapp.dto.UserStatsDto;
import com.fsl.quizapp.entity.AnswerSubmission;
import com.fsl.quizapp.entity.AppUser;
import com.fsl.quizapp.entity.AttemptStatus;
import com.fsl.quizapp.entity.Notification;
import com.fsl.quizapp.entity.Question;
import com.fsl.quizapp.entity.Quiz;
import com.fsl.quizapp.entity.QuizAttempt;
import com.fsl.quizapp.exception.BadRequestException;
import com.fsl.quizapp.exception.NotFoundException;
import com.fsl.quizapp.mapper.QuizMapper;
import com.fsl.quizapp.repository.AnswerSubmissionRepository;
import com.fsl.quizapp.repository.AppUserRepository;
import com.fsl.quizapp.repository.NotificationRepository;
import com.fsl.quizapp.repository.QuizAttemptRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class AttemptService {
    private final QuizService quizService;
    private final AppUserRepository userRepository;
    private final QuizAttemptRepository attemptRepository;
    private final AnswerSubmissionRepository answerRepository;
    private final NotificationRepository notificationRepository;
    private final ScoringService scoringService;
    private final FeedbackService feedbackService;
    private final NotificationService notificationService;

    public AttemptService(
            QuizService quizService,
            AppUserRepository userRepository,
            QuizAttemptRepository attemptRepository,
            AnswerSubmissionRepository answerRepository,
            NotificationRepository notificationRepository,
            ScoringService scoringService,
            FeedbackService feedbackService,
            NotificationService notificationService
    ) {
        this.quizService = quizService;
        this.userRepository = userRepository;
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.notificationRepository = notificationRepository;
        this.scoringService = scoringService;
        this.feedbackService = feedbackService;
        this.notificationService = notificationService;
    }

    @Transactional
    public AttemptQuizResponse startAttempt(Long quizId, StartAttemptRequest request) {
        Quiz quiz = quizService.findQuiz(quizId);
        AppUser user = userRepository.findByEmail(request.email()).orElseGet(AppUser::new);
        user.setName(request.name());
        user.setEmail(request.email());
        user = userRepository.save(user);

        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuiz(quiz);
        attempt.setUser(user);
        attempt.setStatus(AttemptStatus.STARTED);
        attempt.setStartedAt(Instant.now());
        attempt.setTotalQuestions(quiz.getQuestions().size());
        attempt = attemptRepository.save(attempt);
        return new AttemptQuizResponse(attempt.getId(), user.getId(), quiz.getId(), attempt.getStatus().name(), attempt.getStartedAt(), QuizMapper.toDetail(quiz));
    }

    @Transactional
    public AttemptResultDto submitAttempt(Long attemptId, SubmitAttemptRequest request) {
        QuizAttempt attempt = findAttempt(attemptId);
        if (attempt.getStatus() == AttemptStatus.COMPLETED) {
            throw new BadRequestException("Attempt is already completed");
        }
        List<Question> questions = attempt.getQuiz().getQuestions();
        validateSubmittedQuestions(questions, request.answers());
        ScoringService.Score score = scoringService.calculate(questions, request.answers());
        String feedback = feedbackService.calculate(score.percentage());

        answerRepository.deleteByAttemptId(attemptId);
        Map<Long, AnswerRequest> answersByQuestion = request.answers().stream()
                .collect(Collectors.toMap(AnswerRequest::questionId, Function.identity(), (first, second) -> second));
        for (Question question : questions) {
            AnswerRequest answer = answersByQuestion.get(question.getId());
            AnswerSubmission submission = new AnswerSubmission();
            submission.setAttempt(attempt);
            submission.setQuestion(question);
            submission.setSelectedOptionKey(answer == null ? null : answer.selectedOptionKey());
            submission.setCorrect(answer != null && question.getCorrectAnswer().equalsIgnoreCase(answer.selectedOptionKey()));
            answerRepository.save(submission);
        }

        attempt.setStatus(AttemptStatus.COMPLETED);
        attempt.setCompletedAt(Instant.now());
        attempt.setScoreCorrect(score.correct());
        attempt.setTotalQuestions(score.total());
        attempt.setPercentageScore(score.percentage());
        attempt.setFeedbackMessage(feedback);
        QuizAttempt savedAttempt = attemptRepository.save(attempt);
        Notification notification = notificationService.createPending(savedAttempt);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                notificationService.sendAsync(notification.getId());
            }
        });
        return buildResult(savedAttempt);
    }

    @Transactional(readOnly = true)
    public AttemptResultDto getResults(Long attemptId) {
        QuizAttempt attempt = findAttempt(attemptId);
        if (attempt.getStatus() != AttemptStatus.COMPLETED) {
            throw new BadRequestException("Attempt is not completed");
        }
        return buildResult(attempt);
    }

    @Transactional(readOnly = true)
    public List<UserAttemptDto> getUserAttempts(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found: " + userId);
        }
        return attemptRepository.findByUserIdOrderByStartedAtDesc(userId).stream()
                .map(attempt -> new UserAttemptDto(
                        attempt.getId(),
                        attempt.getQuiz().getId(),
                        attempt.getQuiz().getTitle(),
                        attempt.getStatus().name(),
                        attempt.getStartedAt(),
                        attempt.getCompletedAt(),
                        attempt.getScoreCorrect(),
                        attempt.getTotalQuestions(),
                        attempt.getPercentageScore(),
                        attempt.getFeedbackMessage()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public UserStatsDto getUserStats(Long userId) {
        List<QuizAttempt> attempts = attemptRepository.findByUserIdOrderByStartedAtDesc(userId);
        if (attempts.isEmpty() && !userRepository.existsById(userId)) {
            throw new NotFoundException("User not found: " + userId);
        }
        List<QuizAttempt> completed = attempts.stream().filter(a -> a.getStatus() == AttemptStatus.COMPLETED).toList();
        double average = completed.stream().mapToDouble(QuizAttempt::getPercentageScore).average().orElse(0.0);
        double best = completed.stream().mapToDouble(QuizAttempt::getPercentageScore).max().orElse(0.0);
        Instant latest = attempts.isEmpty() ? null : attempts.get(0).getStartedAt();
        return new UserStatsDto(userId, attempts.size(), completed.size(), average, best, latest);
    }

    @Transactional(readOnly = true)
    public NotificationDto getNotification(Long attemptId) {
        Notification notification = notificationRepository.findByAttemptId(attemptId)
                .orElseThrow(() -> new NotFoundException("Notification not found for attempt: " + attemptId));
        return toNotificationDto(notification);
    }

    private QuizAttempt findAttempt(Long attemptId) {
        return attemptRepository.findById(attemptId)
                .orElseThrow(() -> new NotFoundException("Attempt not found: " + attemptId));
    }

    private void validateSubmittedQuestions(List<Question> questions, List<AnswerRequest> answers) {
        List<Long> allowed = questions.stream().map(Question::getId).toList();
        for (AnswerRequest answer : answers) {
            if (!allowed.contains(answer.questionId())) {
                throw new BadRequestException("Question does not belong to this attempt: " + answer.questionId());
            }
        }
    }

    private AttemptResultDto buildResult(QuizAttempt attempt) {
        Map<Long, AnswerSubmission> submissions = answerRepository.findByAttemptId(attempt.getId()).stream()
                .collect(Collectors.toMap(s -> s.getQuestion().getId(), Function.identity()));
        List<QuestionResultDto> breakdown = attempt.getQuiz().getQuestions().stream()
                .map(question -> {
                    AnswerSubmission submission = submissions.get(question.getId());
                    return new QuestionResultDto(
                            question.getId(),
                            submission == null ? null : submission.getSelectedOptionKey(),
                            submission != null && submission.isCorrect(),
                            question.getExplanation()
                    );
                })
                .toList();
        return new AttemptResultDto(
                attempt.getId(),
                attempt.getUser().getId(),
                attempt.getQuiz().getId(),
                attempt.getQuiz().getTitle(),
                attempt.getCompletedAt(),
                attempt.getScoreCorrect(),
                attempt.getTotalQuestions(),
                attempt.getPercentageScore(),
                attempt.getFeedbackMessage(),
                breakdown
        );
    }

    private NotificationDto toNotificationDto(Notification notification) {
        return new NotificationDto(
                notification.getId(),
                notification.getAttempt().getId(),
                notification.getUserName(),
                notification.getUserEmail(),
                notification.getQuizTitle(),
                notification.getScoreSummary(),
                notification.getPercentageScore(),
                notification.getFeedbackMessage(),
                notification.getStatus().name(),
                notification.getErrorMessage(),
                notification.getCreatedAt(),
                notification.getSentAt(),
                notification.getFailedAt()
        );
    }
}

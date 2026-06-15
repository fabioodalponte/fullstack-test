package com.fsl.quizapp.service;

import com.fsl.quizapp.dto.CreateQuizRequest;
import com.fsl.quizapp.dto.QuizDetailDto;
import com.fsl.quizapp.dto.QuizSummaryDto;
import com.fsl.quizapp.entity.Question;
import com.fsl.quizapp.entity.QuestionOption;
import com.fsl.quizapp.entity.Quiz;
import com.fsl.quizapp.exception.BadRequestException;
import com.fsl.quizapp.exception.NotFoundException;
import com.fsl.quizapp.mapper.QuizMapper;
import com.fsl.quizapp.repository.QuizRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuizService {
    private final QuizRepository quizRepository;

    public QuizService(QuizRepository quizRepository) {
        this.quizRepository = quizRepository;
    }

    @Transactional(readOnly = true)
    public List<QuizSummaryDto> listQuizzes() {
        return quizRepository.findAll().stream().map(QuizMapper::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public QuizDetailDto getQuiz(Long quizId) {
        return QuizMapper.toDetail(findQuiz(quizId));
    }

    @Transactional
    public QuizDetailDto createQuiz(CreateQuizRequest request) {
        Quiz quiz = new Quiz();
        quiz.setTitle(request.title());
        quiz.setDescription(request.description());
        request.questions().forEach(questionRequest -> {
            boolean correctOptionExists = questionRequest.options().stream()
                    .anyMatch(option -> option.labelKey().equalsIgnoreCase(questionRequest.correctAnswer()));
            if (!correctOptionExists) {
                throw new BadRequestException("Correct answer must match one of the option labels");
            }
            Question question = new Question();
            question.setText(questionRequest.text());
            question.setCorrectAnswer(questionRequest.correctAnswer());
            question.setExplanation(questionRequest.explanation());
            questionRequest.options().forEach(optionRequest -> {
                QuestionOption option = new QuestionOption();
                option.setLabelKey(optionRequest.labelKey());
                option.setText(optionRequest.text());
                question.addOption(option);
            });
            quiz.addQuestion(question);
        });
        return QuizMapper.toDetail(quizRepository.save(quiz));
    }

    public Quiz findQuiz(Long quizId) {
        return quizRepository.findById(quizId)
                .orElseThrow(() -> new NotFoundException("Quiz not found: " + quizId));
    }
}

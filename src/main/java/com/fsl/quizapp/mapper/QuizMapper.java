package com.fsl.quizapp.mapper;

import com.fsl.quizapp.dto.OptionDto;
import com.fsl.quizapp.dto.QuestionDto;
import com.fsl.quizapp.dto.QuizDetailDto;
import com.fsl.quizapp.dto.QuizSummaryDto;
import com.fsl.quizapp.entity.Question;
import com.fsl.quizapp.entity.QuestionOption;
import com.fsl.quizapp.entity.Quiz;
import java.util.Comparator;

public final class QuizMapper {
    private QuizMapper() {
    }

    public static QuizSummaryDto toSummary(Quiz quiz) {
        return new QuizSummaryDto(quiz.getId(), quiz.getTitle(), quiz.getDescription());
    }

    public static QuizDetailDto toDetail(Quiz quiz) {
        return new QuizDetailDto(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getQuestions().stream()
                        .sorted(Comparator.comparing(Question::getId, Comparator.nullsLast(Long::compareTo)))
                        .map(QuizMapper::toQuestion)
                        .toList()
        );
    }

    private static QuestionDto toQuestion(Question question) {
        return new QuestionDto(
                question.getId(),
                question.getText(),
                question.getOptions().stream()
                        .sorted(Comparator.comparing(QuestionOption::getLabelKey))
                        .map(option -> new OptionDto(option.getId(), option.getLabelKey(), option.getText()))
                        .toList()
        );
    }
}

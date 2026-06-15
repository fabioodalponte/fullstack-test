package com.fsl.quizapp.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fsl.quizapp.dto.AnswerRequest;
import com.fsl.quizapp.entity.Question;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ScoringServiceTest {
    private final ScoringService scoringService = new ScoringService();

    @Test
    void scoresAllCorrect() {
        ScoringService.Score score = scoringService.calculate(questions(), List.of(
                new AnswerRequest(1L, "A"),
                new AnswerRequest(2L, "B"),
                new AnswerRequest(3L, "C")
        ));

        assertThat(score.correct()).isEqualTo(3);
        assertThat(score.percentage()).isEqualTo(100.0);
    }

    @Test
    void scoresPartiallyCorrect() {
        ScoringService.Score score = scoringService.calculate(questions(), List.of(
                new AnswerRequest(1L, "A"),
                new AnswerRequest(2L, "A"),
                new AnswerRequest(3L, "C")
        ));

        assertThat(score.correct()).isEqualTo(2);
        assertThat(score.percentage()).isEqualTo(66.66666666666667);
    }

    @Test
    void scoresNoneCorrect() {
        ScoringService.Score score = scoringService.calculate(questions(), List.of(
                new AnswerRequest(1L, "D"),
                new AnswerRequest(2L, "D"),
                new AnswerRequest(3L, "D")
        ));

        assertThat(score.correct()).isZero();
        assertThat(score.percentage()).isZero();
    }

    private List<Question> questions() {
        return List.of(question(1L, "A"), question(2L, "B"), question(3L, "C"));
    }

    private Question question(Long id, String correctAnswer) {
        Question question = new Question();
        ReflectionTestUtils.setField(question, "id", id);
        question.setCorrectAnswer(correctAnswer);
        return question;
    }
}
